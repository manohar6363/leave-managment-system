package com.lms.controller;

// =============================================
// LeaveApiController.java
// REST API controller for leave request operations.
// All endpoints require JWT authentication.
// EMPLOYEE can apply and view own leaves.
// MANAGER can view all, approve, and reject leaves.
// =============================================

import com.lms.dto.LeaveRequestDto;
import com.lms.dto.LeaveResponseDto;
import com.lms.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.lms.dto.ApprovalHistoryDto;
import com.lms.service.ApprovalHistoryService;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveApiController {

    private final LeaveService leaveService;
    private final ApprovalHistoryService approvalHistoryService;

    // =============================================
    // POST /api/leaves/apply
    // EMPLOYEE: Submit a new leave request
    // =============================================
    @PostMapping("/apply")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<LeaveResponseDto> applyLeave(
            @Valid @RequestBody LeaveRequestDto dto,
            Authentication authentication
    ) {
        String username = authentication.getName();
        LeaveResponseDto response = leaveService.applyLeave(username, dto);
        return ResponseEntity.ok(response);
    }

    // =============================================
    // GET /api/leaves/my-leaves
    // EMPLOYEE: View own leave requests
    // =============================================
    @GetMapping("/my-leaves")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<List<LeaveResponseDto>> getMyLeaves(Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(leaveService.getMyLeaves(username));
    }

    // =============================================
    // GET /api/leaves/all
    // MANAGER: View all leave requests
    // =============================================
    @GetMapping("/all")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<LeaveResponseDto>> getAllLeaves() {
        return ResponseEntity.ok(leaveService.getAllLeaves());
    }

    // =============================================
    // GET /api/leaves/pending
    // MANAGER: View all PENDING leave requests
    // =============================================
    @GetMapping("/pending")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<LeaveResponseDto>> getPendingLeaves() {
        return ResponseEntity.ok(leaveService.getPendingLeaves());
    }

    // =============================================
    // PUT /api/leaves/approve/{id}
    // MANAGER: Approve a leave request
    // =============================================
    @PutMapping("/approve/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<LeaveResponseDto> approveLeave(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "") String remarks,
            Authentication authentication
    ) {
        String performedBy = authentication.getName();
        return ResponseEntity.ok(leaveService.approveLeave(id, performedBy, remarks));
    }

    // =============================================
    // PUT /api/leaves/reject/{id}
    // MANAGER: Reject a leave request
    // =============================================
    @PutMapping("/reject/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<LeaveResponseDto> rejectLeave(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "") String remarks,
            Authentication authentication
    ) {
        String performedBy = authentication.getName();
        return ResponseEntity.ok(leaveService.rejectLeave(id, performedBy, remarks));
    }
    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER')")
    public ResponseEntity<List<ApprovalHistoryDto>> getLeaveHistory(@PathVariable Long id) {
        return ResponseEntity.ok(approvalHistoryService.getHistoryForLeave(id));
    }
}
