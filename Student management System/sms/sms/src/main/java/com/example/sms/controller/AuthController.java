// src/main/java/com/example/sms/controller/AuthController.java
package com.example.sms.controller;

import com.example.sms.dto.AuthDtos;
import com.example.sms.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Open registration for students
    @PostMapping("/register-student")
    public ResponseEntity<Long> registerStudent(@Valid @RequestBody AuthDtos.RegisterStudentRequest req) {
        return ResponseEntity.ok(authService.registerStudent(req));
    }

    // Use Basic Auth header to call this; returns current user info
    @GetMapping("/me")
    public ResponseEntity<AuthDtos.AuthMeResponse> me() {
        return ResponseEntity.ok(authService.authMe());
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody AuthDtos.ChangePasswordRequest req) {
        authService.changePassword(req);
        return ResponseEntity.ok().build();
    }
}