package com.university.lecturemanagement.service;

import com.university.lecturemanagement.model.*;
import com.university.lecturemanagement.repository.AttendanceQRCodeRepository;
import com.university.lecturemanagement.repository.AttendanceRecordRepository;
import com.university.lecturemanagement.repository.LectureScheduleRepository;
import com.university.lecturemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceService {

    private final AttendanceRecordRepository attendanceRecordRepository;
    private final AttendanceQRCodeRepository qrCodeRepository;
    private final LectureScheduleRepository scheduleRepository;
    private final UserRepository userRepository;
    private final QRCodeService qrCodeService;

    public AttendanceRecord markAttendance(String qrCodeId, String encryptedData,
                                           Long studentId, Double latitude, Double longitude) {

        // Verify QR code
        if (!qrCodeService.verifyQRCode(qrCodeId, encryptedData)) {
            throw new RuntimeException("Invalid or expired QR code");
        }

        AttendanceQRCode qrCode = qrCodeRepository.findByQrCodeId(qrCodeId)
                .orElseThrow(() -> new RuntimeException("QR code not found"));

        // Verify location
        boolean locationVerified = qrCodeService.verifyLocation(qrCode, latitude, longitude, 50);

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        AttendanceRecord record = new AttendanceRecord();
        record.setStudent(student);
        record.setLectureSchedule(qrCode.getLectureSchedule());
        record.setQrCode(qrCode);
        record.setMarkedAt(LocalDateTime.now());
        record.setStudentLatitude(latitude);
        record.setStudentLongitude(longitude);
        record.setLocationVerified(locationVerified);
        record.setStatus(AttendanceRecord.AttendanceStatus.PRESENT);

        if (!locationVerified) {
            record.setVerificationRemarks("Location verification failed");
        }

        return attendanceRecordRepository.save(record);
    }

    public AttendanceQRCode generateQRCode(Long scheduleId) {
        LectureSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        return qrCodeService.generateQRCode(schedule);
    }

    public List<AttendanceRecord> getAttendanceByStudent(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return attendanceRecordRepository.findByStudent(student);
    }

    public List<AttendanceRecord> getAttendanceBySchedule(Long scheduleId) {
        LectureSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        return attendanceRecordRepository.findByLectureSchedule(schedule);
    }

    public void markAbsent(Long studentId, Long scheduleId, String remarks) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        LectureSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        AttendanceRecord record = new AttendanceRecord();
        record.setStudent(student);
        record.setLectureSchedule(schedule);
        record.setMarkedAt(LocalDateTime.now());
        record.setStatus(AttendanceRecord.AttendanceStatus.ABSENT);
        record.setVerificationRemarks(remarks);

        attendanceRecordRepository.save(record);
    }

    public List<AttendanceRecord> getAttendanceReport(LocalDateTime startDate, LocalDateTime endDate) {
        return attendanceRecordRepository.findByMarkedAtBetween(startDate, endDate);
    }
}