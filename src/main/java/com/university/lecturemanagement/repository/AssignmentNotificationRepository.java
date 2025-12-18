package com.university.lecturemanagement.repository;

import com.university.lecturemanagement.model.Assignment;
import com.university.lecturemanagement.model.AssignmentNotification;
import com.university.lecturemanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AssignmentNotificationRepository extends JpaRepository<AssignmentNotification, Long> {

    List<AssignmentNotification> findBySentToIdOrderBySentAtDesc(Long userId);

    // Add this method to fix the error
    boolean existsByAssignmentAndSentToAndType(Assignment assignment, User sentTo, AssignmentNotification.NotificationType type);

    // Alternative: Using @Query annotation if the above doesn't work
    @Query("SELECT CASE WHEN COUNT(n) > 0 THEN true ELSE false END " +
            "FROM AssignmentNotification n " +
            "WHERE n.assignment = :assignment " +
            "AND n.sentTo = :sentTo " +
            "AND n.type = :type")
    boolean existsNotification(@Param("assignment") Assignment assignment,
                               @Param("sentTo") User sentTo,
                               @Param("type") AssignmentNotification.NotificationType type);

    // Other methods...
}