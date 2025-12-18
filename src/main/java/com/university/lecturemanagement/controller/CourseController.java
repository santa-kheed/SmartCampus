package com.university.lecturemanagement.controller;

import com.university.lecturemanagement.model.Course;
import com.university.lecturemanagement.model.StudentEnrollment;
import com.university.lecturemanagement.repository.CourseRepository;
import com.university.lecturemanagement.repository.StudentEnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseRepository courseRepository;
    private final StudentEnrollmentRepository enrollmentRepository;

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        return courseRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<Course>> getCoursesByDepartment(@PathVariable Long departmentId) {
        List<Course> courses = courseRepository.findByDepartmentId(departmentId);
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/lecturer/{lecturerId}")
    public ResponseEntity<List<Course>> getCoursesByLecturer(@PathVariable Long lecturerId) {
        List<Course> courses = courseRepository.findByLecturerId(lecturerId);
        return ResponseEntity.ok(courses);
    }

    @PostMapping("/enroll")
    public ResponseEntity<?> enrollStudent(@RequestBody StudentEnrollment enrollment) {
        try {
            StudentEnrollment savedEnrollment = enrollmentRepository.save(enrollment);
            return ResponseEntity.ok(savedEnrollment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{courseId}/students")
    public ResponseEntity<List<StudentEnrollment>> getCourseStudents(@PathVariable Long courseId) {
        Course course = new Course();
        course.setId(courseId);
        List<StudentEnrollment> enrollments = enrollmentRepository.findByCourse(course);
        return ResponseEntity.ok(enrollments);
    }
}