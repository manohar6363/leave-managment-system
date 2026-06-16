package com.lms.service;

// =============================================
// ApprovalHistoryService.java
// Handles recording and retrieval of approval
// history entries for leave requests.
// Called internally by LeaveService on every
// status-changing action.
// =============================================

import com.lms.dto.ApprovalHistoryDto;
import com.lms.entity.ApprovalHistory;
import com.lms.entity.LeaveRequest;
import com.lms.enums.ApprovalAction;
import com.lms.repository.ApprovalHistoryRepository;
import com.lms.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApprovalHistoryService {

    private final ApprovalHistoryRepository approvalHistoryRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    // =============================================
    // Record a new history entry for a leave action
    // Called by LeaveService after every state change
    // =============================================
    @Transactional
    public void record(LeaveRequest leaveRequest, ApprovalAction action,
                       String performedBy, String remarks) {
        ApprovalHistory history = ApprovalHistory.builder()
                .leaveRequest(leaveRequest)
                .action(action)
                .performedBy(performedBy)
                .remarks(remarks)
                .actionDate(LocalDateTime.now())
                .build();

        approvalHistoryRepository.save(history);
    }

    // =============================================
    // Get full audit trail for a given leave request
    // =============================================
    @Transactional(readOnly = true)
    public List<ApprovalHistoryDto> getHistoryForLeave(Long leaveId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new RuntimeException("Leave request not found: " + leaveId));

        return approvalHistoryRepository
                .findByLeaveRequestOrderByActionDateAsc(leaveRequest)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // =============================================
    // Helper: Map ApprovalHistory entity to DTO
    // =============================================
    private ApprovalHistoryDto mapToDto(ApprovalHistory history) {
        return ApprovalHistoryDto.builder()
                .id(history.getId())
                .leaveId(history.getLeaveRequest().getId())
                .action(history.getAction())
                .performedBy(history.getPerformedBy())
                .remarks(history.getRemarks())
                .actionDate(history.getActionDate())
                .build();
    }
}