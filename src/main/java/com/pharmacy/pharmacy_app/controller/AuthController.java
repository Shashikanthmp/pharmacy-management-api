package com.pharmacy.pharmacy_app.controller;

import com.pharmacy.pharmacy_app.dto.*;
import com.pharmacy.pharmacy_app.entity.User;
import com.pharmacy.pharmacy_app.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        User savedUser = authService.register(request);
        return ResponseEntity.ok(new AuthResponse(
                "Registration successful. Please verify your email.",
                null
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        authService.login(request);
        return ResponseEntity.ok(new AuthResponse(
                "OTP sent to your email. Please verify to complete login.",
                null
        ));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        String token = authService.verifyOtpAndGenerateToken(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(new AuthResponse(
                "Login successful",
                token
        ));
    }
}