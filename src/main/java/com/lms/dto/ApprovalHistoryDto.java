package com.lms.dto;

// =============================================
// ApprovalHistoryDto.java
// DTO for returning approval history entries
// to the client — never exposes entity internals.
// =============================================

import com.lms.enums.ApprovalAction;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalHistoryDto {

    private Long id;
    private Long leaveId;
    private ApprovalAction action;
    private String performedBy;
    private String remarks;
    private LocalDateTime actionDate;
}