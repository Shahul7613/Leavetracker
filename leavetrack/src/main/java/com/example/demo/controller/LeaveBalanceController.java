package com.example.demo.controller;

import com.example.demo.entity.LeaveBalance;
import com.example.demo.entity.SchoolUser;
import com.example.demo.repository.SchoolUserRepository;
import com.example.demo.service.LeaveBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/balances")
@RequiredArgsConstructor
public class LeaveBalanceController {

    private final LeaveBalanceService balanceService;
    private final SchoolUserRepository userRepository;

    @GetMapping("/my")
    public ResponseEntity<List<LeaveBalance>> getMyBalances(Principal principal) {
        SchoolUser user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(balanceService.getStudentBalances(user.getId()));
    }
}
