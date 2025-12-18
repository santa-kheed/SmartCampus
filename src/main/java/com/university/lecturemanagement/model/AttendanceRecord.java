package com.university.lecturemanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance_records")
@Data
public class AttendanceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne
    @JoinColumn(name = "lecture_schedule_id", nullable = false)
    private LectureSchedule lectureSchedule;

    @ManyToOne
    @JoinColumn(name = "qr_code_id")
    private AttendanceQRCode qrCode;

    @Column(nullable = false)
    private LocalDateTime markedAt;

    private double studentLatitude;
    private double studentLongitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttendanceStatus status;

    private boolean locationVerified = false;
    private String verificationRemarks;

    @PrePersist
    protected void onCreate() {
        markedAt = LocalDateTime.now();
    }

    public enum AttendanceStatus {
        PRESENT, LATE, ABSENT, EXCUSED
    }
}