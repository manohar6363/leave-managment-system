package com.lms.service;

// =============================================
// LeaveService.java
// Business logic for leave request management.
// - applyLeave(): employee submits a new leave request
// - getMyLeaves(): employee fetches their own requests
// - getAllLeaves(): manager fetches all requests
// - getPendingLeaves(): manager fetches PENDING requests
// - approveLeave(): manager approves a request
// - rejectLeave(): manager rejects a request
// =============================================

import com.lms.dto.LeaveRequestDto;
import com.lms.dto.LeaveResponseDto;
import com.lms.entity.LeaveRequest;
import com.lms.entity.User;
import com.lms.enums.LeaveStatus;
import com.lms.repository.LeaveRequestRepository;
import com.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lms.enums.ApprovalAction;
import com.lms.service.ApprovalHistoryService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final UserRepository userRepository;
    private final ApprovalHistoryService approvalHistoryService;

    // =============================================
    // Employee: Apply for a leave
    // =============================================
    @Transactional
    public LeaveResponseDto applyLeave(String username, LeaveRequestDto dto) {
        User employee = getUser(username);

        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new RuntimeException("End date cannot be before start date");
        }

        LeaveRequest leaveRequest = LeaveRequest.builder()
                .reason(dto.getReason())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .status(LeaveStatus.PENDING)
                .employee(employee)
                .build();

        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);

        // Record submission in approval history
        approvalHistoryService.record(saved, ApprovalAction.SUBMITTED, username, "Leave request submitted");

        return mapToResponseDto(saved);
    }

    // =============================================
    // Employee: Get own leave requests
    // =============================================
    @Transactional(readOnly = true)
    public List<LeaveResponseDto> getMyLeaves(String username) {
        User employee = getUser(username);
        return leaveRequestRepository.findByEmployee(employee)
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    // =============================================
    // Manager: Get all leave requests
    // =============================================
    @Transactional(readOnly = true)
    public List<LeaveResponseDto> getAllLeaves() {
        return leaveRequestRepository.findAllByOrderByStartDateDesc()
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    // =============================================
    // Manager: Get all PENDING leave requests
    // =============================================
    @Transactional(readOnly = true)
    public List<LeaveResponseDto> getPendingLeaves() {
        return leaveRequestRepository.findByStatus(LeaveStatus.PENDING)
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    // =============================================
    // Manager: Approve a leave request
    // =============================================
    @Transactional
    public LeaveResponseDto approveLeave(Long leaveId, String performedBy, String remarks) {
        LeaveRequest leaveRequest = getLeaveRequest(leaveId);
        leaveRequest.setStatus(LeaveStatus.APPROVED);
        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);

        // Record approval in history
        approvalHistoryService.record(saved, ApprovalAction.APPROVED, performedBy, remarks);

        return mapToResponseDto(saved);
    }

    // =============================================
    // Manager: Reject a leave request
    // =============================================
    @Transactional
    public LeaveResponseDto rejectLeave(Long leaveId, String performedBy, String remarks) {
        LeaveRequest leaveRequest = getLeaveRequest(leaveId);
        leaveRequest.setStatus(LeaveStatus.REJECTED);
        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);

        // Record rejection in history
        approvalHistoryService.record(saved, ApprovalAction.REJECTED, performedBy, remarks);

        return mapToResponseDto(saved);
    }

    // =============================================
    // Helper: Load user by username or throw
    // =============================================
    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    // =============================================
    // Helper: Load leave request by ID or throw
    // =============================================
    private LeaveRequest getLeaveRequest(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave request not found: " + id));
    }

    // =============================================
    // Helper: Map LeaveRequest entity to DTO
    // =============================================
    private LeaveResponseDto mapToResponseDto(LeaveRequest lr) {
        return LeaveResponseDto.builder()
                .id(lr.getId())
                .reason(lr.getReason())
                .startDate(lr.getStartDate())
                .endDate(lr.getEndDate())
                .status(lr.getStatus())
                .employeeName(lr.getEmployee().getUsername())
                .employeeEmail(lr.getEmployee().getEmail())
                .employeeId(lr.getEmployee().getId())
                .build();
    }
}
