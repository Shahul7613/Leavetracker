package com.example.demo.controller;

import com.example.demo.dto.LeaveRequestDto;
import com.example.demo.dto.LeaveResponseDto;
import com.example.demo.service.LeaveRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    @PostMapping
    public ResponseEntity<LeaveResponseDto> submitRequest(@RequestBody LeaveRequestDto dto, Principal principal) {
        return ResponseEntity.ok(leaveRequestService.submitRequest(dto, principal.getName()));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Void> approveRequest(@PathVariable Long id, Principal principal) {
        leaveRequestService.approveRequest(id, principal.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Void> rejectRequest(@PathVariable Long id, Principal principal) {
        leaveRequestService.rejectRequest(id, principal.getName());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/student")
    public ResponseEntity<Page<LeaveResponseDto>> getStudentRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Principal principal) {
        return ResponseEntity.ok(leaveRequestService.getStudentRequests(principal.getName(), PageRequest.of(page, size)));
    }

    @GetMapping("/teacher")
    public ResponseEntity<Page<LeaveResponseDto>> getTeacherRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Principal principal) {
        return ResponseEntity.ok(leaveRequestService.getTeacherRequests(principal.getName(), PageRequest.of(page, size)));
    }
}
