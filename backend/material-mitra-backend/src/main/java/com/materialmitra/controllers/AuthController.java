package com.materialmitra.controllers;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.dto.AuthResponse;
import com.materialmitra.dto.LoginRequest;
import com.materialmitra.dto.RegisterRequest;
import com.materialmitra.entity.User;
import com.materialmitra.repository.UserRepository;
import com.materialmitra.security.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

        if (request == null
                || isBlank(request.getName())
                || isBlank(request.getEmail())
                || isBlank(request.getPassword())) {

            return ResponseEntity.badRequest()
                    .body("Name, email and password are required");
        }

        String name = request.getName().trim();
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String password = request.getPassword();

        if (!email.contains("@")) {
            return ResponseEntity.badRequest().body("Enter a valid email address");
        }

        if (password.length() < 6) {
            return ResponseEntity.badRequest()
                    .body("Password must be at least 6 characters");
        }

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body("Email already registered");
        }

        String role = "SUPPLIER";

        if (!isBlank(request.getRole())) {
            String normalized = request.getRole().trim().toUpperCase(Locale.ROOT);

            if (!"SUPPLIER".equals(normalized)
                    && !"BUYER".equals(normalized)
                    && !"VERIFIER".equals(normalized)) {
                return ResponseEntity.badRequest()
                        .body("Role must be SUPPLIER, BUYER or VERIFIER");
            }

            role = normalized;
        }

        User user = new User(
                name,
                email,
                passwordEncoder.encode(password),
                role
        );

        User savedUser = userRepository.save(user);

        String token = jwtService.generateToken(savedUser.getEmail());

        return ResponseEntity.ok(
                new AuthResponse(
                        token,
                        "Registration successful",
                        savedUser.getId(),
                        savedUser.getName(),
                        savedUser.getEmail(),
                        savedUser.getRole()
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        if (request == null
                || isBlank(request.getEmail())
                || isBlank(request.getPassword())) {

            return ResponseEntity.badRequest()
                    .body("Email and password are required");
        }

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.getPassword()
                    )
            );
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }

        User user = userRepository.findByEmail(email).orElse(null);

        String token = jwtService.generateToken(email);

        return ResponseEntity.ok(
                new AuthResponse(
                        token,
                        "Login successful",
                        user != null ? user.getId() : null,
                        user != null ? user.getName() : null,
                        email,
                        user != null ? user.getRole() : "SUPPLIER"
                )
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
