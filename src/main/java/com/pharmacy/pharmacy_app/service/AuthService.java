package com.pharmacy.pharmacy_app.service;

import com.pharmacy.pharmacy_app.dto.RegisterRequest;
import com.pharmacy.pharmacy_app.dto.LoginRequest;
import com.pharmacy.pharmacy_app.entity.User;
import com.pharmacy.pharmacy_app.repository.UserRepository;
import com.pharmacy.pharmacy_app.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final JwtUtil jwtUtil;

    public User register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .mfaEnabled(true)
                .emailVerified(false)
                .role(User.Role.CUSTOMER)
                .build();

        return userRepository.save(user);
    }

    public void login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        otpService.generateAndSendOtp(user.getEmail());
    }

    public String verifyOtpAndGenerateToken(String email, String otp) {
        boolean valid = otpService.verifyOtp(email, otp);

        if (!valid) {
            throw new RuntimeException("Invalid or expired OTP");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setEmailVerified(true);
        userRepository.save(user);

        return jwtUtil.generateToken(user.getEmail());
    }
}