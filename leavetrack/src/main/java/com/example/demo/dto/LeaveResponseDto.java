package com.example.demo.dto;

import com.example.demo.entity.LeaveRequest;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class LeaveResponseDto {
    private Long id;
    private String studentName;
    private String leaveTypeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private LeaveRequest.LeaveStatus status;
    private String reason;
}
