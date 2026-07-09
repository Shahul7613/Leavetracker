package com.example.demo.service;

import com.example.demo.entity.LeaveBalance;
import com.example.demo.repository.LeaveBalanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveBalanceService {

    private final LeaveBalanceRepository leaveBalanceRepository;

    @Transactional
    public void deductBalance(Long studentId, Long leaveTypeId, int days) {
        LeaveBalance balance = leaveBalanceRepository
                .findByStudentIdAndLeaveTypeId(studentId, leaveTypeId)
                .orElseThrow(() -> new RuntimeException("Balance not found"));

        if (balance.getDaysRemaining() < days) {
            throw new RuntimeException("Insufficient leave balance");
        }

        balance.setDaysUsed(balance.getDaysUsed() + days);
        balance.setDaysRemaining(balance.getDaysRemaining() - days);
        leaveBalanceRepository.save(balance);
    }

    public List<LeaveBalance> getStudentBalances(Long studentId) {
        return leaveBalanceRepository.findByStudentId(studentId);
    }
}
