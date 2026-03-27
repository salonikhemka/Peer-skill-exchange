package com.peerskill.controller;

import com.peerskill.entity.User;
import com.peerskill.repository.UserRepository;
import com.peerskill.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Handles user registration and login.
 * These endpoints are PUBLIC — no JWT required (configured in SecurityConfig).
 *
 * Register flow:
 *   1. Check email not already taken
 *   2. Hash password with BCrypt
 *   3. Save user
 *   4. Generate JWT
 *   5. Return {token, userId, name}
 *
 * Login flow:
 *   1. Find user by email
 *   2. Verify password against BCrypt hash
 *   3. Generate JWT
 *   4. Return {token, userId, name}
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private UserRepository userRepository;
    @Autowired private JwtUtils jwtUtils;
    @Autowired private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String name  = body.get("name");
        String password = body.get("password");
        String department = body.get("department");

        // Validate required fields
        if (email == null || name == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "name, email and password are required"));
        }

        // Check for duplicate email
        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already in use"));
        }

        // Build and save the user
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password)); // BCrypt hash — never plaintext
        user.setDepartment(department);
        User saved = userRepository.save(user);

        // Issue JWT
        String token = jwtUtils.generateToken(saved.getId());

        return ResponseEntity.ok(Map.of(
            "token",  token,
            "userId", saved.getId(),
            "name",   saved.getName()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        // Look up user by email
        return userRepository.findByEmail(email)
            .map(user -> {
                // Verify password — matches() compares plaintext to BCrypt hash
                if (!passwordEncoder.matches(password, user.getPasswordHash())) {
                    return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
                }
                String token = jwtUtils.generateToken(user.getId());
                return ResponseEntity.ok(Map.of(
                    "token",  token,
                    "userId", user.getId(),
                    "name",   user.getName()
                ));
            })
            .orElse(ResponseEntity.status(401).body(Map.of("error", "Invalid credentials")));
    }
}
