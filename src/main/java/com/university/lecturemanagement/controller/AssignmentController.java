package com.university.lecturemanagement.controller;

import com.university.lecturemanagement.model.Assignment;
import com.university.lecturemanagement.model.AssignmentNotification;
import com.university.lecturemanagement.model.AssignmentSubmission;
import com.university.lecturemanagement.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping("/create")
    public ResponseEntity<?> createAssignment(@RequestBody Assignment assignment) {
        try {
            Assignment savedAssignment = assignmentService.createAssignment(assignment);
            return ResponseEntity.ok(savedAssignment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<?> getCourseAssignments(@PathVariable Long courseId) {
        try {
            // Implementation for getting assignments by course
            return ResponseEntity.ok("Course assignments");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitAssignment(@RequestBody AssignmentSubmission submission) {
        try {
            // Implementation for submitting assignment
            return ResponseEntity.ok("Assignment submitted");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/notifications/{userId}")
    public ResponseEntity<List<AssignmentNotification>> getUserNotifications(@PathVariable Long userId) {
        try {
            List<AssignmentNotification> notifications = assignmentService.getUserNotifications(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/notifications/{notificationId}/read")
    public ResponseEntity<?> markNotificationAsRead(@PathVariable Long notificationId) {
        try {
            assignmentService.markNotificationAsRead(notificationId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/deadlines/upcoming")
    public ResponseEntity<?> getUpcomingDeadlines() {
        try {
            // Implementation for getting upcoming deadlines
            return ResponseEntity.ok("Upcoming deadlines");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}