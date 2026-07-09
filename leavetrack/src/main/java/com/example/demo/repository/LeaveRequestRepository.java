package com.example.demo.repository;

import com.example.demo.entity.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    Page<LeaveRequest> findByStudentId(Long studentId, Pageable pageable);
    Page<LeaveRequest> findByAcademicClass_Teacher_IdAndStatus(Long teacherId, LeaveRequest.LeaveStatus status, Pageable pageable);
    Page<LeaveRequest> findByAcademicClass_Teacher_Id(Long teacherId, Pageable pageable);
}
