package com.inventorysaas.app.service;

import com.inventorysaas.app.entity.User;
import com.inventorysaas.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // body: { "name": "...", "email": "...", "password": "..." }
    public User register(Map<String, String> body) {
        String name = body.get("name");
        String email = body.get("email");
        String password = body.get("password");

        if (email == null || password == null) {
            throw new IllegalArgumentException("email and password are required");
        }
        if (password.length() < 8) {
            throw new IllegalArgumentException("password must be at least 8 characters");
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("An account with that email already exists");
        }

        User user = new User();
        user.setName(name != null ? name : email);
        user.setEmail(email);
        user.setRole("consumer");
        user.setPasswordHash(passwordEncoder.encode(password));
        return userRepository.save(user);
    }

    // body: { "email": "...", "password": "..." }
    public User login(Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        if (email == null || password == null) {
            throw new IllegalArgumentException("email and password are required");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (user.getPasswordHash() == null || "UNSET".equals(user.getPasswordHash())
                || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return user;
    }

    // body: { "email": "..." }
    // Always responds the same way whether or not the email exists, so people
    // can't use this endpoint to check which emails are registered.
    public void forgotPassword(Map<String, String> body) {
        String email = body.get("email");
        if (email == null) {
            throw new IllegalArgumentException("email is required");
        }

        userRepository.findByEmail(email).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(15));
            userRepository.save(user);
            emailService.sendPasswordResetEmail(user, token);
        });
    }

    // body: { "token": "...", "newPassword": "..." }
    public void resetPassword(Map<String, String> body) {
        String token = body.get("token");
        String newPassword = body.get("newPassword");

        if (token == null || newPassword == null) {
            throw new IllegalArgumentException("token and newPassword are required");
        }
        if (newPassword.length() < 8) {
            throw new IllegalArgumentException("password must be at least 8 characters");
        }

        User user = userRepository.findByResetToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset link"));

        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("This reset link has expired. Please request a new one.");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }
}
