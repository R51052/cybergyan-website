package com.cybergyan.controller;

import com.cybergyan.model.Membership;

import com.cybergyan.service.MembershipService;
import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/membership")
@CrossOrigin(origins = {"http://localhost:5500", "http://127.0.0.1:5500"})
public class MembershipController {

    private final MembershipService membershipService;

    public MembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    // POST /api/membership - Save a new membership application
    @PostMapping
    public ResponseEntity<Map<String, Object>> createMembership(@Valid @RequestBody Membership membership) {
        Membership saved = membershipService.saveMembership(membership);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Welcome to CyberGyan! Your membership application has been submitted.");
        response.put("data", saved);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/membership - Retrieve all membership applications
    @GetMapping
    public ResponseEntity<List<Membership>> getAllMemberships() {
        return ResponseEntity.ok(membershipService.getAllMemberships());
    }

    // GET /api/membership/count - Safe public count (exposes no personal data)
    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getMembershipCount() {
        Map<String, Long> body = new HashMap<>();
        body.put("count", membershipService.getMembershipCount());
        return ResponseEntity.ok(body);
    }

    // GET /api/membership/{id} - Retrieve a single membership application
    @GetMapping("/{id}")
    public ResponseEntity<?> getMembershipById(@PathVariable Long id) {
        return membershipService.getMembershipById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Membership application not found with id: " + id);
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

    @ExceptionHandler({IllegalStateException.class, DataIntegrityViolationException.class})
    public ResponseEntity<Map<String, String>> handleDuplicateEmail() {
        Map<String, String> body = new HashMap<>();
        body.put("error", "A membership application with this email address already exists.");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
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
}
