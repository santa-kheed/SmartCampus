package com.university.lecturemanagement.controller;

import com.university.lecturemanagement.model.AttendanceRecord;
import com.university.lecturemanagement.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/mark")
    public ResponseEntity<?> markAttendance(@RequestBody Map<String, Object> request) {
        try {
            String qrCodeId = (String) request.get("qrCodeId");
            String encryptedData = (String) request.get("encryptedData");
            Long studentId = Long.valueOf(request.get("studentId").toString());
            Double latitude = (Double) request.get("latitude");
            Double longitude = (Double) request.get("longitude");

            AttendanceRecord record = attendanceService.markAttendance(
                    qrCodeId, encryptedData, studentId, latitude, longitude);

            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}