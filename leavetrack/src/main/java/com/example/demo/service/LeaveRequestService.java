package com.example.demo.service;

import com.example.demo.dto.LeaveRequestDto;
import com.example.demo.dto.LeaveResponseDto;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final SchoolUserRepository userRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final AcademicClassRepository classRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveBalanceService balanceService;

    @Transactional
    public LeaveResponseDto submitRequest(LeaveRequestDto dto, String username) {
        SchoolUser student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LeaveType leaveType = leaveTypeRepository.findById(dto.getLeaveTypeId())
                .orElseThrow(() -> new RuntimeException("Leave type not found"));

        AcademicClass academicClass = classRepository.findById(dto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        if (dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new RuntimeException("Start date cannot be after end date");
        }

        long requestedDays = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;

        LeaveBalance balance = leaveBalanceRepository
                .findByStudentIdAndLeaveTypeId(student.getId(), leaveType.getId())
                .orElseThrow(() -> new RuntimeException("Leave balance not initialized"));

        if (balance.getDaysRemaining() < requestedDays) {
            throw new RuntimeException("Insufficient leave balance. You requested " + requestedDays
                    + " days, but you only have " + balance.getDaysRemaining() + " days remaining.");
        }

        LeaveRequest request = new LeaveRequest();
        request.setStudent(student);
        request.setAcademicClass(academicClass);
        request.setLeaveType(leaveType);
        request.setStartDate(dto.getStartDate());
        request.setEndDate(dto.getEndDate());
        request.setReason(dto.getReason());
        request.setStatus(LeaveRequest.LeaveStatus.PENDING);

        leaveRequestRepository.save(request);
        return mapToDto(request);
    }

    @Transactional
    public void approveRequest(Long requestId, String teacherUsername) {
        LeaveRequest request = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (request.getStatus() != LeaveRequest.LeaveStatus.PENDING) {
            throw new RuntimeException("Request is not in PENDING status");
        }

        SchoolUser teacher = userRepository.findByUsername(teacherUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!request.getAcademicClass().getTeacher().getId().equals(teacher.getId())) {
            throw new RuntimeException("You are not authorized to approve this request");
        }

        long requestedDays = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        balanceService.deductBalance(request.getStudent().getId(), request.getLeaveType().getId(), (int) requestedDays);

        request.setStatus(LeaveRequest.LeaveStatus.APPROVED);
        leaveRequestRepository.save(request);
    }

    @Transactional
    public void rejectRequest(Long requestId, String teacherUsername) {
        LeaveRequest request = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (request.getStatus() != LeaveRequest.LeaveStatus.PENDING) {
            throw new RuntimeException("Request is not in PENDING status");
        }

        SchoolUser teacher = userRepository.findByUsername(teacherUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!request.getAcademicClass().getTeacher().getId().equals(teacher.getId())) {
            throw new RuntimeException("You are not authorized to reject this request");
        }

        request.setStatus(LeaveRequest.LeaveStatus.REJECTED);
        leaveRequestRepository.save(request);
    }

    public Page<LeaveResponseDto> getStudentRequests(String username, Pageable pageable) {
        SchoolUser student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return leaveRequestRepository.findByStudentId(student.getId(), pageable)
                .map(this::mapToDto);
    }

    public Page<LeaveResponseDto> getTeacherRequests(String username, Pageable pageable) {
        SchoolUser teacher = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return leaveRequestRepository.findByAcademicClass_Teacher_Id(teacher.getId(), pageable)
                .map(this::mapToDto);
    }

    private LeaveResponseDto mapToDto(LeaveRequest request) {
        LeaveResponseDto dto = new LeaveResponseDto();
        dto.setId(request.getId());
        dto.setStudentName(request.getStudent().getFullName());
        dto.setLeaveTypeName(request.getLeaveType().getTypeName());
        dto.setStartDate(request.getStartDate());
        dto.setEndDate(request.getEndDate());
        dto.setStatus(request.getStatus());
        dto.setReason(request.getReason());
        return dto;
    }
}
