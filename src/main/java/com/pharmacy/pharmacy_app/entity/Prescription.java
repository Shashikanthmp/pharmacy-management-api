package com.pharmacy.pharmacy_app.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "prescriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String doctorName;

    private String notes;

    @Column(nullable = false)
    private String fileUrl; // path/URL to the uploaded prescription image or PDF

    @Enumerated(EnumType.STRING)
    private Status status;

    private LocalDateTime uploadedAt;

    public enum Status {
        PENDING, APPROVED, REJECTED
    }
}