package com.lms.config;

// =============================================
// ApplicationConfig.java
// Application-level beans configuration.
// Provides UserDetailsService implementation
// that loads User from the database by username.
// =============================================

import com.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {

    private final UserRepository userRepository;

    // =============================================
    // UserDetailsService: loads user from DB by username
    // Used by Spring Security for authentication
    // =============================================
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}
