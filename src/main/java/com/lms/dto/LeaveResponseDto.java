package com.lms.dto;

// =============================================
// LeaveResponseDto.java
// DTO for returning leave request data to the UI.
// Flattens the entity relationship so the template
// can access employee name directly.
// =============================================

import com.lms.enums.LeaveStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveResponseDto {

    private Long id;
    private String reason;
    private LocalDate startDate;
    private LocalDate endDate;
    private LeaveStatus status;
    private String employeeName;
    private String employeeEmail;
    private Long employeeId;
}
