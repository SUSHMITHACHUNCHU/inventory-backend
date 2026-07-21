package com.inventorysaas.app.controller;

import com.inventorysaas.app.entity.User;
import com.inventorysaas.app.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // body: { "name": "...", "email": "...", "password": "..." }
    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody Map<String, String> body) {
        return ResponseEntity.status(201).body(authService.register(body));
    }

    // body: { "email": "...", "password": "..." }
    @PostMapping("/login")
    public User login(@RequestBody Map<String, String> body) {
        return authService.login(body);
    }

    // body: { "email": "..." }
    // Always returns a generic success message, whether or not the email is registered.
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody Map<String, String> body) {
        authService.forgotPassword(body);
        return ResponseEntity.ok(Map.of("message", "If that email is registered, a reset link has been sent."));
    }

    // body: { "token": "...", "newPassword": "..." }
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody Map<String, String> body) {
        authService.resetPassword(body);
        return ResponseEntity.ok(Map.of("message", "Password updated. You can now sign in."));
    }
}
