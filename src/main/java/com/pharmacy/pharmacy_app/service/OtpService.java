package com.pharmacy.pharmacy_app.service;

import com.pharmacy.pharmacy_app.entity.OtpToken;
import com.pharmacy.pharmacy_app.repository.OtpTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpTokenRepository otpTokenRepository;
    private final EmailService emailService;

    public void generateAndSendOtp(String email) {
        String otp = String.format("%06d", new Random().nextInt(999999));

        OtpToken token = OtpToken.builder()
                .email(email)
                .otpCode(otp)
                .expiryTime(LocalDateTime.now().plusMinutes(5))
                .used(false)
                .build();

        otpTokenRepository.save(token);
        emailService.sendOtpEmail(email, otp);
    }

    public boolean verifyOtp(String email, String otp) {
        Optional<OtpToken> latest = otpTokenRepository.findTopByEmailOrderByIdDesc(email);

        if (latest.isEmpty()) return false;

        OtpToken token = latest.get();

        if (token.isUsed()) return false;
        if (token.getExpiryTime().isBefore(LocalDateTime.now())) return false;
        if (!token.getOtpCode().equals(otp)) return false;

        token.setUsed(true);
        otpTokenRepository.save(token);
        return true;
    }
}