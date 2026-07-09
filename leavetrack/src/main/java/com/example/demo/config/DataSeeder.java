package com.example.demo.config;

import com.example.demo.entity.AcademicClass;
import com.example.demo.entity.LeaveBalance;
import com.example.demo.entity.LeaveType;
import com.example.demo.entity.SchoolUser;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final LeaveTypeRepository leaveTypeRepository;
    private final SchoolUserRepository userRepository;
    private final AcademicClassRepository classRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Seed leave types
        if (leaveTypeRepository.count() == 0) {
            leaveTypeRepository.save(new LeaveType(null, "Sick Leave", 10));
            leaveTypeRepository.save(new LeaveType(null, "Personal Leave", 5));
            leaveTypeRepository.save(new LeaveType(null, "Academic Leave", 15));
        }

        // Seed default teacher
        if (userRepository.findByUsername("teacher").isEmpty()) {
            SchoolUser teacher = new SchoolUser();
            teacher.setUsername("teacher");
            teacher.setPassword(passwordEncoder.encode("password"));
            teacher.setRole(SchoolUser.UserRole.TEACHER);
            teacher.setFullName("Default Teacher");
            userRepository.save(teacher);
        }

        // Seed default student
        if (userRepository.findByUsername("student").isEmpty()) {
            SchoolUser student = new SchoolUser();
            student.setUsername("student");
            student.setPassword(passwordEncoder.encode("password"));
            student.setRole(SchoolUser.UserRole.STUDENT);
            student.setFullName("Default Student");
            userRepository.save(student);

            // Seed leave balances for default student
            List<LeaveType> leaveTypes = leaveTypeRepository.findAll();
            SchoolUser savedStudent = userRepository.findByUsername("student").get();
            for (LeaveType type : leaveTypes) {
                if (leaveBalanceRepository.findByStudentIdAndLeaveTypeId(savedStudent.getId(), type.getId()).isEmpty()) {
                    LeaveBalance balance = new LeaveBalance();
                    balance.setStudent(savedStudent);
                    balance.setLeaveType(type);
                    balance.setDaysUsed(0);
                    balance.setDaysRemaining(type.getMaxDays());
                    leaveBalanceRepository.save(balance);
                }
            }
        }

        // Seed academic classes
        if (classRepository.count() == 0) {
            SchoolUser teacher = userRepository.findByUsername("teacher").get();
            classRepository.save(new AcademicClass(null, "Class A", teacher));
            classRepository.save(new AcademicClass(null, "Class B", teacher));
        }
    }
}
