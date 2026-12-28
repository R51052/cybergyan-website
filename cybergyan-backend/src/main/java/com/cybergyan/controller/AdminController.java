package com.cybergyan.controller;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cybergyan.model.Contact;
import com.cybergyan.service.AdminService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

/**
 * REST controller for CyberGyan Admin authentication, dashboard overview,
 * and viewing contact submissions.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final CsrfTokenRepository csrfTokenRepository;

    @Value("${server.servlet.session.cookie.secure:false}")
    private boolean secureCookie;

    public AdminController(
        AdminService adminService,
        AuthenticationManager authenticationManager,
        SecurityContextRepository securityContextRepository,
        CsrfTokenRepository csrfTokenRepository
    ) {
        this.adminService = adminService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.csrfTokenRepository = csrfTokenRepository;
    }

    // GET /api/admin/csrf - Issues/returns CSRF token for the current session
    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> getCsrfToken(CsrfToken csrfToken) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("token", csrfToken.getToken());
        body.put("headerName", csrfToken.getHeaderName());
        body.put("parameterName", csrfToken.getParameterName());
        return ResponseEntity.ok(body);
    }

    // POST /api/admin/login - Authenticate administrator and create HttpOnly session
    @PostMapping("/login")
public ResponseEntity<Map<String, Object>> login(
    @Valid @RequestBody LoginRequest loginRequest,
    HttpServletRequest request,
    HttpServletResponse response
) {
    try {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.username().trim(),
                loginRequest.password()
            )
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(context, request, response);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Login successful.");
        body.put("username", authentication.getName());

        return ResponseEntity.ok(body);

    } catch (AuthenticationException ex) {
        SecurityContextHolder.clearContext();

        Map<String, Object> body = new HashMap<>();
        body.put("error", "Invalid username or password.");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }
}

    // POST /api/admin/logout - Invalidate server-side session and expire session cookie
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
        HttpServletRequest request,
        HttpServletResponse response,
        Authentication authentication
    ) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);

        Cookie cookie = new Cookie("JSESSIONID", "");
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookie);
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        Map<String, String> body = new HashMap<>();
        body.put("message", "Logged out successfully.");
        return ResponseEntity.ok(body);
    }

    // GET /api/admin/me - Return current authenticated admin session details
    @GetMapping("/me")
public ResponseEntity<Map<String, Object>> currentAdmin(
        Authentication authentication) {

    Map<String, Object> body = new LinkedHashMap<>();

    if (authentication == null || !authentication.isAuthenticated()) {
        body.put("authenticated", false);
        body.put("message", "Admin is not logged in.");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    List<String> roles = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .toList();

    body.put("authenticated", true);
    body.put("username", authentication.getName());
    body.put("roles", roles);

    return ResponseEntity.ok(body);
}
    // GET /api/admin/dashboard - Return real contact submission metrics and recent entries
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardSummary());
    }

    // GET /api/admin/contacts - Retrieve all contact submissions (newest first)
    @GetMapping("/contacts")
    public ResponseEntity<List<Contact>> getAllContacts() {
        return ResponseEntity.ok(adminService.getAllContacts());
    }

    // GET /api/admin/contacts/{id} - Retrieve a single contact submission
    @GetMapping("/contacts/{id}")
    public ResponseEntity<?> getContactById(@PathVariable Long id) {
        return adminService.getContactById(id)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Contact submission not found with id: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            });
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> details = new LinkedHashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            details.put(err.getField(), err.getDefaultMessage());
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "Please fix the highlighted validation errors.");
        body.put("details", details);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson() {
        Map<String, String> body = new HashMap<>();
        body.put("error", "Invalid JSON request body.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> handleDatabaseError() {
        Map<String, String> body = new HashMap<>();
        body.put("error", "Unable to process your request due to a database error. Please try again.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    public record LoginRequest(
        @NotBlank(message = "Username is required")
        String username,

        @NotBlank(message = "Password is required")
        String password
    ) {}
}
