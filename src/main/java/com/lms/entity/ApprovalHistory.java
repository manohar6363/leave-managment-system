package com.lms.entity;

// =============================================
// ApprovalHistory.java
// JPA Entity representing an audit trail entry
// for every action taken on a LeaveRequest.
// Actions: SUBMITTED, APPROVED, REJECTED
// =============================================

import com.lms.enums.ApprovalAction;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "approval_histories")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The leave request this history entry belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leave_id", nullable = false)
    private LeaveRequest leaveRequest;

    // Action taken: SUBMITTED, APPROVED, REJECTED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalAction action;

    // Username of whoever performed the action
    @Column(nullable = false)
    private String performedBy;

    // Optional remarks from the manager (or system note on submission)
    @Column(length = 500)
    private String remarks;

    // Timestamp when the action was performed
    @Column(nullable = false)
    private LocalDateTime actionDate;

    // Auto-populate actionDate before insert
    @PrePersist
    public void prePersist() {
        if (this.actionDate == null) {
            this.actionDate = LocalDateTime.now();
        }
    }
}