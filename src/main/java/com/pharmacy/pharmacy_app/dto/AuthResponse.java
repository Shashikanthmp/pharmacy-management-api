package com.pharmacy.pharmacy_app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String message;
    private String token; // null until MFA/OTP step is complete
}