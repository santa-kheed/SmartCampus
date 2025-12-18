package com.university.lecturemanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "attendance_qr_codes")
@Data
public class AttendanceQRCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "lecture_schedule_id", nullable = false)
    private LectureSchedule lectureSchedule;

    @Column(nullable = false, unique = true)
    private String qrCodeId = UUID.randomUUID().toString();

    @Column(nullable = false)
    private String encryptedData;

    @Column(nullable = false)
    private LocalDateTime generatedAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private double venueLatitude;

    @Column(nullable = false)
    private double venueLongitude;

    private boolean isActive = true;

    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDateTime.now();
    }
}