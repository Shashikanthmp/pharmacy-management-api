package com.pharmacy.pharmacy_app.controller;

import com.pharmacy.pharmacy_app.dto.PrescriptionResponse;
import com.pharmacy.pharmacy_app.service.PrescriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    @PostMapping("/upload")
    public ResponseEntity<?> upload(
            Authentication authentication,
            @RequestParam("doctorName") String doctorName,
            @RequestParam(value = "notes", required = false) String notes,
            @RequestParam("file") MultipartFile file) throws IOException {

        String userEmail = authentication.getName();
        PrescriptionResponse response = prescriptionService.uploadPrescription(userEmail, doctorName, notes, file);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<PrescriptionResponse>> getMyPrescriptions(Authentication authentication) {
        String userEmail = authentication.getName();
        return ResponseEntity.ok(prescriptionService.getMyPrescriptions(userEmail));
    }
}