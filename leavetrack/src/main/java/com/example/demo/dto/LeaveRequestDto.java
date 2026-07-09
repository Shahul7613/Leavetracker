package com.example.demo.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class LeaveRequestDto {
    private Long leaveTypeId;
    private Long classId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
}
