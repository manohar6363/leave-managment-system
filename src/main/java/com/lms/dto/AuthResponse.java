package com.lms.dto;

// =============================================
// AuthResponse.java
// DTO returned after successful login or registration.
// Contains JWT token and basic user information.
// Used by the REST API layer (/api/auth/*).
// =============================================

import com.lms.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String username;
    private String email;
    private Role role;
    private String message;
}
