package com.example.demo.service;

import com.example.demo.dto.AuthRequestDto;
import com.example.demo.dto.AuthResponseDto;
import com.example.demo.dto.RegisterDto;
import com.example.demo.entity.LeaveBalance;
import com.example.demo.entity.LeaveType;
import com.example.demo.entity.SchoolUser;
import com.example.demo.repository.LeaveBalanceRepository;
import com.example.demo.repository.LeaveTypeRepository;
import com.example.demo.repository.SchoolUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SchoolUserRepository userRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponseDto login(AuthRequestDto request) {
        SchoolUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponseDto(token, user.getRole().name(), user.getUsername());
    }

    @Transactional
    public AuthResponseDto register(RegisterDto request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already taken");
        }

        SchoolUser user = new SchoolUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setFullName(request.getFullName());
        userRepository.save(user);

        if (user.getRole() == SchoolUser.UserRole.STUDENT) {
            List<LeaveType> leaveTypes = leaveTypeRepository.findAll();
            for (LeaveType type : leaveTypes) {
                LeaveBalance balance = new LeaveBalance();
                balance.setStudent(user);
                balance.setLeaveType(type);
                balance.setDaysUsed(0);
                balance.setDaysRemaining(type.getMaxDays());
                leaveBalanceRepository.save(balance);
            }
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponseDto(token, user.getRole().name(), user.getUsername());
    }
}
