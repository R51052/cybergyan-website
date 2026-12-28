package com.cybergyan.controller;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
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
import com.cybergyan.service.ContactService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    // POST /api/contact - Save contact form submission
    @PostMapping
    public ResponseEntity<Map<String, Object>> createContact(
            @Valid @RequestBody Contact contact) {

        Contact saved = contactService.saveContact(contact);

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
            "message",
            "Thank you for contacting CyberGyan! Your message has been received."
        );

        response.put("data", saved);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/contact - Retrieve all contact submissions
    @GetMapping
    public ResponseEntity<List<Contact>> getAllContacts() {
        return ResponseEntity.ok(contactService.getAllContacts());
    }

    // GET /api/contact/{id} - Retrieve one contact submission
    @GetMapping("/{id}")
    public ResponseEntity<?> getContactById(@PathVariable Long id) {

        return contactService.getContactById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> {

                    Map<String, String> error = new HashMap<>();

                    error.put(
                        "error",
                        "Contact submission not found with id: " + id
                    );

                    return ResponseEntity
                            .status(HttpStatus.NOT_FOUND)
                            .body(error);
                });
    }

    // Handle validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> details = new LinkedHashMap<>();

        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            details.put(
                error.getField(),
                error.getDefaultMessage()
            );
        }

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
            "error",
            "Please fix the highlighted validation errors."
        );

        response.put("details", details);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // Handle invalid JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson() {

        Map<String, String> response = new HashMap<>();

        response.put("error", "Invalid JSON request body.");

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // Handle database errors
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> handleDatabaseError() {

        Map<String, String> response = new HashMap<>();

        response.put(
            "error",
            "Unable to save your message due to a database error. Please try again."
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
}