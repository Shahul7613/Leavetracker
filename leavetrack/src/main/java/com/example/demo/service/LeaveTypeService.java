package com.example.demo.service;

import com.example.demo.entity.LeaveType;
import com.example.demo.repository.LeaveTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveTypeService {

    private final LeaveTypeRepository leaveTypeRepository;

    public LeaveType createLeaveType(LeaveType leaveType) {
        if (leaveTypeRepository.findByTypeName(leaveType.getTypeName()).isPresent()) {
            throw new RuntimeException("Leave type already exists");
        }
        return leaveTypeRepository.save(leaveType);
    }

    public List<LeaveType> getAll() {
        return leaveTypeRepository.findAll();
    }
}
