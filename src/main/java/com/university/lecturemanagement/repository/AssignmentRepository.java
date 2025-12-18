package com.university.lecturemanagement.repository;

import com.university.lecturemanagement.model.Assignment;
import com.university.lecturemanagement.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByCourse(Course course);
    List<Assignment> findByDeadlineBetween(LocalDateTime start, LocalDateTime end);
    List<Assignment> findByCreatedById(Long userId);
}