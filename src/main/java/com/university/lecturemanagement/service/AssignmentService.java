package com.university.lecturemanagement.service;

import com.university.lecturemanagement.model.*;
import com.university.lecturemanagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentNotificationRepository notificationRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public Assignment createAssignment(Assignment assignment) {
        Assignment savedAssignment = assignmentRepository.save(assignment);
        notifyStudentsAboutNewAssignment(savedAssignment);
        return savedAssignment;
    }

    private void notifyStudentsAboutNewAssignment(Assignment assignment) {
        List<User> enrolledStudents = enrollmentRepository
                .findByCourse(assignment.getCourse())
                .stream()
                .map(StudentEnrollment::getStudent)
                .toList();

        for (User student : enrolledStudents) {
            AssignmentNotification notification = new AssignmentNotification();
            notification.setAssignment(assignment);
            notification.setSentTo(student);
            notification.setType(AssignmentNotification.NotificationType.NEW_ASSIGNMENT);
            notification.setMessage(String.format(
                    "New %s assigned: %s. Deadline: %s",
                    assignment.getType(),
                    assignment.getTitle(),
                    assignment.getDeadline()
            ));

            notificationRepository.save(notification);
            sendRealTimeNotification(student, notification);
        }
    }

    @Scheduled(fixedRate = 60000)
    public void sendScheduledReminders() {
        LocalDateTime now = LocalDateTime.now();

        List<Assignment> upcomingAssignments = assignmentRepository
                .findByDeadlineBetween(now, now.plusHours(24));

        for (Assignment assignment : upcomingAssignments) {
            long hoursUntilDeadline = ChronoUnit.HOURS.between(now, assignment.getDeadline());

            if (hoursUntilDeadline == 24 || hoursUntilDeadline == 1) {
                sendDeadlineReminder(assignment, hoursUntilDeadline);
            }
        }
    }

    private void sendDeadlineReminder(Assignment assignment, long hoursUntilDeadline) {
        List<User> enrolledStudents = enrollmentRepository
                .findByCourse(assignment.getCourse())
                .stream()
                .map(StudentEnrollment::getStudent)
                .toList();

        for (User student : enrolledStudents) {
            boolean alreadySent = notificationRepository.existsByAssignmentAndSentToAndType(
                    assignment,
                    student,
                    AssignmentNotification.NotificationType.DEADLINE_REMINDER);

            if (!alreadySent) {
                AssignmentNotification notification = new AssignmentNotification();
                notification.setAssignment(assignment);
                notification.setSentTo(student);
                notification.setType(AssignmentNotification.NotificationType.DEADLINE_REMINDER);
                notification.setMessage(String.format(
                        "Reminder: %s due in %d hours",
                        assignment.getTitle(),
                        hoursUntilDeadline
                ));

                notificationRepository.save(notification);
                sendRealTimeNotification(student, notification);
            }
        }
    }

    private void sendRealTimeNotification(User user, AssignmentNotification notification) {
        messagingTemplate.convertAndSendToUser(
                user.getUsername(),
                "/queue/assignments",
                notification
        );
    }

    public List<AssignmentNotification> getUserNotifications(Long userId) {
        return notificationRepository.findBySentToIdOrderBySentAtDesc(userId);
    }

    public void markNotificationAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
            notificationRepository.save(notification);
        });
    }
}