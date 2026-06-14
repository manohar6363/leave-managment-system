package com.lms.controller;

// =============================================
// WebController.java
// MVC controller for serving Thymeleaf HTML pages.
// Handles page navigation and model population.
// Uses JWT from cookies to authorize access.
// =============================================

import com.lms.dto.LeaveResponseDto;
import com.lms.service.LeaveService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final LeaveService leaveService;

    // =============================================
    // GET / -> redirect to login
    // =============================================
    @GetMapping("/")
    public String index(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return redirectByRole(authentication);
        }
        return "redirect:/login";
    }

    // =============================================
    // GET /login -> login.html
    // =============================================
    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return redirectByRole(authentication);
        }
        return "login";
    }

    // =============================================
    // GET /register -> register.html
    // =============================================
    @GetMapping("/register")
    public String registerPage(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return redirectByRole(authentication);
        }
        return "register";
    }

    // =============================================
    // GET /logout -> clears jwt cookie, redirects to /login
    // =============================================
    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("jwt", null);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
        return "redirect:/login?logout";
    }

    // =============================================
    // GET /employee/dashboard -> employee-dashboard.html
    // =============================================
    @GetMapping("/employee/dashboard")
    public String employeeDashboard(Model model, Authentication authentication) {
        model.addAttribute("username", authentication.getName());
        return "employee-dashboard";
    }

    // =============================================
    // GET /employee/apply-leave -> apply-leave.html
    // =============================================
    @GetMapping("/employee/apply-leave")
    public String applyLeavePage(Model model, Authentication authentication) {
        model.addAttribute("username", authentication.getName());
        return "apply-leave";
    }

    // =============================================
    // GET /employee/my-leaves -> my-leaves.html
    // Loads employee's own leave requests into model
    // =============================================
    @GetMapping("/employee/my-leaves")
    public String myLeavesPage(Model model, Authentication authentication) {
        String username = authentication.getName();
        List<LeaveResponseDto> leaves = leaveService.getMyLeaves(username);
        model.addAttribute("username", username);
        model.addAttribute("leaves", leaves);
        return "my-leaves";
    }

    // =============================================
    // GET /manager/dashboard -> manager-dashboard.html
    // =============================================
    @GetMapping("/manager/dashboard")
    public String managerDashboard(Model model, Authentication authentication) {
        model.addAttribute("username", authentication.getName());
        long pendingCount = leaveService.getPendingLeaves().size();
        model.addAttribute("pendingCount", pendingCount);
        return "manager-dashboard";
    }

    // =============================================
    // GET /manager/pending-requests -> pending-requests.html
    // Loads all pending leave requests into model
    // =============================================
    @GetMapping("/manager/pending-requests")
    public String pendingRequestsPage(Model model, Authentication authentication) {
        model.addAttribute("username", authentication.getName());
        List<LeaveResponseDto> pendingLeaves = leaveService.getPendingLeaves();
        model.addAttribute("leaves", pendingLeaves);
        return "pending-requests";
    }

    // =============================================
    // GET /manager/all-requests -> all requests page
    // Loads all leave requests for manager
    // =============================================
    @GetMapping("/manager/all-requests")
    public String allRequestsPage(Model model, Authentication authentication) {
        model.addAttribute("username", authentication.getName());
        List<LeaveResponseDto> allLeaves = leaveService.getAllLeaves();
        model.addAttribute("leaves", allLeaves);
        return "pending-requests";
    }

    // =============================================
    // Helper: redirect user based on their role
    // =============================================
    private String redirectByRole(Authentication authentication) {
        boolean isManager = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
        return isManager ? "redirect:/manager/dashboard" : "redirect:/employee/dashboard";
    }
}
