package com.university.lecturemanagement.repository;

import com.university.lecturemanagement.model.Assignment;
import com.university.lecturemanagement.model.AssignmentSubmission;
import com.university.lecturemanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, Long> {

    List<AssignmentSubmission> findByAssignment(Assignment assignment);

    List<AssignmentSubmission> findByStudent(User student);

    Optional<AssignmentSubmission> findByAssignmentAndStudent(Assignment assignment, User student);

    @Query("SELECT s FROM AssignmentSubmission s WHERE s.assignment.id = :assignmentId AND s.status = :status")
    List<AssignmentSubmission> findByAssignmentIdAndStatus(@Param("assignmentId") Long assignmentId,
                                                           @Param("status") AssignmentSubmission.SubmissionStatus status);

    @Query("SELECT s FROM AssignmentSubmission s WHERE s.student.id = :studentId AND s.assignment.course.id = :courseId")
    List<AssignmentSubmission> findByStudentIdAndCourseId(@Param("studentId") Long studentId,
                                                          @Param("courseId") Long courseId);

    @Query("SELECT s FROM AssignmentSubmission s WHERE s.submittedAt >= :startDate AND s.submittedAt <= :endDate")
    List<AssignmentSubmission> findBySubmissionDateRange(@Param("startDate") LocalDateTime startDate,
                                                         @Param("endDate") LocalDateTime endDate);

    @Query("SELECT s FROM AssignmentSubmission s WHERE s.assignment.deadline < s.submittedAt AND s.status = 'LATE'")
    List<AssignmentSubmission> findLateSubmissions();

    @Query("SELECT COUNT(s) FROM AssignmentSubmission s WHERE s.assignment.id = :assignmentId")
    long countByAssignmentId(@Param("assignmentId") Long assignmentId);

    @Query("SELECT s FROM AssignmentSubmission s WHERE s.assignment.id = :assignmentId AND s.submittedAt IS NOT NULL ORDER BY s.submittedAt DESC")
    List<AssignmentSubmission> findLatestSubmissionsByAssignment(@Param("assignmentId") Long assignmentId);

    @Query("SELECT s FROM AssignmentSubmission s WHERE s.student.id = :studentId AND s.gradedAt IS NOT NULL")
    List<AssignmentSubmission> findGradedSubmissionsByStudent(@Param("studentId") Long studentId);

    @Query("SELECT s FROM AssignmentSubmission s WHERE s.pointsAwarded IS NOT NULL AND s.assignment.id = :assignmentId ORDER BY s.pointsAwarded DESC")
    List<AssignmentSubmission> findGradedSubmissionsByAssignment(@Param("assignmentId") Long assignmentId);

    @Query("SELECT AVG(s.pointsAwarded) FROM AssignmentSubmission s WHERE s.assignment.id = :assignmentId AND s.pointsAwarded IS NOT NULL")
    Double findAverageGradeByAssignment(@Param("assignmentId") Long assignmentId);
}