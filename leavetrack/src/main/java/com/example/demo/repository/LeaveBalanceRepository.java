package com.example.demo.repository;

import com.example.demo.entity.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {
    Optional<LeaveBalance> findByStudentIdAndLeaveTypeId(Long studentId, Long leaveTypeId);
    List<LeaveBalance> findByStudentId(Long studentId);
}
