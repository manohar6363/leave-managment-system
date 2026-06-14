package com.lms.repository;

// =============================================
// LeaveRequestRepository.java
// Spring Data JPA repository for LeaveRequest entity.
// Provides queries for employee-specific and status-based lookups.
// =============================================

import com.lms.entity.LeaveRequest;
import com.lms.entity.User;
import com.lms.enums.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    // Get all leave requests submitted by a specific employee
    List<LeaveRequest> findByEmployee(User employee);

    // Get leave requests filtered by status (e.g., all PENDING requests for manager)
    List<LeaveRequest> findByStatus(LeaveStatus status);

    // Get leave requests for a specific employee filtered by status
    List<LeaveRequest> findByEmployeeAndStatus(User employee, LeaveStatus status);

    // Get all leave requests ordered by start date descending
    List<LeaveRequest> findAllByOrderByStartDateDesc();
}
