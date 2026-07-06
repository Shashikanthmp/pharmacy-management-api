package com.pharmacy.pharmacy_app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class PrescriptionResponse {
    private Long id;
    private String doctorName;
    private String notes;
    private String fileUrl;
    private String status;
    private LocalDateTime uploadedAt;
}