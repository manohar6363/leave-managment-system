package com.lms;

// =============================================
// LeaveManagementApplication.java
// Entry point for the Leave Management System.
// Bootstraps the Spring Boot application.
// =============================================

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LeaveManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(LeaveManagementApplication.class, args);
    }
}
