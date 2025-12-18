package com.university.lecturemanagement.controller;

import com.university.lecturemanagement.csp.TimetableConstraintSolver;
import com.university.lecturemanagement.model.LectureSchedule;
import com.university.lecturemanagement.service.LectureScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/timetable")
@RequiredArgsConstructor
public class TimetableController {

    private final LectureScheduleService scheduleService;
    private final TimetableConstraintSolver constraintSolver;

    @GetMapping("/schedules")
    public ResponseEntity<List<LectureSchedule>> getAllSchedules() {
        return ResponseEntity.ok(scheduleService.getAllSchedules());
    }

    @PostMapping("/schedule")
    public ResponseEntity<?> createSchedule(@RequestBody LectureSchedule schedule) {
        try {
            LectureSchedule savedSchedule = scheduleService.createSchedule(schedule);
            return ResponseEntity.ok(savedSchedule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/schedule/{id}")
    public ResponseEntity<?> deleteSchedule(@PathVariable Long id) {
        try {
            scheduleService.deleteSchedule(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/conflicts/{scheduleId}")
    public ResponseEntity<?> checkConflicts(@PathVariable Long scheduleId) {
        try {
            // Implementation for checking conflicts for a specific schedule
            return ResponseEntity.ok("Conflict check completed");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getStudentTimetable(@PathVariable Long studentId) {
        try {
            // Implementation for getting student's timetable
            return ResponseEntity.ok("Student timetable");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}