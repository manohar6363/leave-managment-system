package com.lms.repository;

// =============================================
// ApprovalHistoryRepository.java
// Spring Data JPA repository for ApprovalHistory.
// Supports lookups by leave request and performer.
// =============================================

import com.lms.entity.ApprovalHistory;
import com.lms.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, Long> {

    // Get full audit trail for a specific leave request, oldest first
    List<ApprovalHistory> findByLeaveRequestOrderByActionDateAsc(LeaveRequest leaveRequest);

    // Get all actions performed by a specific user (manager audit)
    List<ApprovalHistory> findByPerformedBy(String performedBy);
}