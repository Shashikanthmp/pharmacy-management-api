package com.pharmacy.pharmacy_app.service;

import com.pharmacy.pharmacy_app.dto.PrescriptionResponse;
import com.pharmacy.pharmacy_app.entity.Prescription;
import com.pharmacy.pharmacy_app.entity.User;
import com.pharmacy.pharmacy_app.repository.PrescriptionRepository;
import com.pharmacy.pharmacy_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public PrescriptionResponse uploadPrescription(String userEmail, String doctorName,
                                                   String notes, MultipartFile file) throws IOException {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath);

        Prescription prescription = Prescription.builder()
                .user(user)
                .doctorName(doctorName)
                .notes(notes)
                .fileUrl(filePath.toString())
                .status(Prescription.Status.PENDING)
                .uploadedAt(LocalDateTime.now())
                .build();

        Prescription saved = prescriptionRepository.save(prescription);
        return mapToResponse(saved);
    }

    public List<PrescriptionResponse> getMyPrescriptions(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return prescriptionRepository.findByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PrescriptionResponse mapToResponse(Prescription p) {
        return new PrescriptionResponse(
                p.getId(),
                p.getDoctorName(),
                p.getNotes(),
                p.getFileUrl(),
                p.getStatus().name(),
                p.getUploadedAt()
        );
    }
}