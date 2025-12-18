package com.university.lecturemanagement.repository;

import com.university.lecturemanagement.model.Course;
import com.university.lecturemanagement.model.StudentEnrollment;
import com.university.lecturemanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StudentEnrollmentRepository extends JpaRepository<StudentEnrollment, Long> {
    List<StudentEnrollment> findByStudent(User student);
    List<StudentEnrollment> findByCourse(Course course);
    boolean existsByStudentAndCourse(User student, Course course);

    // Add this method if not present:
    List<StudentEnrollment> findByStudentId(Long studentId);
    List<StudentEnrollment> findByCourseId(Long courseId);
}