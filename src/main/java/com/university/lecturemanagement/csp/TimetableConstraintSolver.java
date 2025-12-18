package com.university.lecturemanagement.csp;

import com.university.lecturemanagement.model.*;
import com.university.lecturemanagement.repository.StudentEnrollmentRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Component
@RequiredArgsConstructor
public class TimetableConstraintSolver {

    private final StudentEnrollmentRepository enrollmentRepository;

    public CSPResult detectClashes(LectureSchedule proposedSchedule,
                                   List<LectureSchedule> existingSchedules,
                                   List<User> enrolledStudents) {
        CSPResult result = new CSPResult();
        result.setProposedSchedule(proposedSchedule);

        checkVenueClashes(proposedSchedule, existingSchedules, result);
        checkLecturerClashes(proposedSchedule, existingSchedules, result);
        checkStudentClashes(proposedSchedule, existingSchedules, enrolledStudents, result);

        return result;
    }

    private void checkVenueClashes(LectureSchedule proposed,
                                   List<LectureSchedule> existing,
                                   CSPResult result) {
        existing.stream()
                .filter(schedule -> schedule.getVenue().getId().equals(proposed.getVenue().getId()))
                .filter(schedule -> schedule.getDayOfWeek() == proposed.getDayOfWeek())
                .filter(schedule -> isTimeOverlap(
                        schedule.getStartTime(),
                        schedule.getEndTime(),
                        proposed.getStartTime(),
                        proposed.getEndTime()))
                .findFirst()
                .ifPresent(clashingSchedule -> {
                    result.addClash(new ClashInfo(
                            "VENUE_CONFLICT",
                            String.format("Venue %s is already booked for %s at %s-%s",
                                    proposed.getVenue().getName(),
                                    clashingSchedule.getCourse().getCourseName(),
                                    clashingSchedule.getStartTime(),
                                    clashingSchedule.getEndTime()),
                            clashingSchedule
                    ));
                });
    }

    private void checkLecturerClashes(LectureSchedule proposed,
                                      List<LectureSchedule> existing,
                                      CSPResult result) {
        Long lecturerId = proposed.getCourse().getLecturer().getId();

        existing.stream()
                .filter(schedule -> schedule.getCourse().getLecturer().getId().equals(lecturerId))
                .filter(schedule -> schedule.getDayOfWeek() == proposed.getDayOfWeek())
                .filter(schedule -> isTimeOverlap(
                        schedule.getStartTime(),
                        schedule.getEndTime(),
                        proposed.getStartTime(),
                        proposed.getEndTime()))
                .findFirst()
                .ifPresent(clashingSchedule -> {
                    result.addClash(new ClashInfo(
                            "LECTURER_CONFLICT",
                            String.format("Lecturer %s has another class (%s) at this time",
                                    proposed.getCourse().getLecturer().getFullName(),
                                    clashingSchedule.getCourse().getCourseName()),
                            clashingSchedule
                    ));
                });
    }

    private void checkStudentClashes(LectureSchedule proposed,
                                     List<LectureSchedule> existing,
                                     List<User> enrolledStudents,
                                     CSPResult result) {
        // Get all course IDs that enrolled students are taking
        Set<Long> studentCourseIds = new HashSet<>();
        for (User student : enrolledStudents) {
            List<StudentEnrollment> enrollments = enrollmentRepository.findByStudent(student);
            for (StudentEnrollment enrollment : enrollments) {
                studentCourseIds.add(enrollment.getCourse().getId());
            }
        }

        // Find conflicting schedules for these courses
        List<LectureSchedule> conflictingStudentSchedules = new ArrayList<>();
        for (LectureSchedule schedule : existing) {
            if (studentCourseIds.contains(schedule.getCourse().getId()) &&
                    schedule.getDayOfWeek() == proposed.getDayOfWeek() &&
                    isTimeOverlap(schedule.getStartTime(), schedule.getEndTime(),
                            proposed.getStartTime(), proposed.getEndTime())) {
                conflictingStudentSchedules.add(schedule);
            }
        }

        if (!conflictingStudentSchedules.isEmpty()) {
            Map<Long, List<LectureSchedule>> conflictsByStudent = new HashMap<>();

            for (User student : enrolledStudents) {
                List<LectureSchedule> studentConflicts = new ArrayList<>();
                List<StudentEnrollment> studentEnrollments = enrollmentRepository.findByStudent(student);

                for (LectureSchedule conflictSchedule : conflictingStudentSchedules) {
                    for (StudentEnrollment enrollment : studentEnrollments) {
                        if (enrollment.getCourse().getId().equals(conflictSchedule.getCourse().getId())) {
                            studentConflicts.add(conflictSchedule);
                            break;
                        }
                    }
                }

                if (!studentConflicts.isEmpty()) {
                    conflictsByStudent.put(student.getId(), studentConflicts);
                }
            }

            if (!conflictsByStudent.isEmpty()) {
                result.addClash(new ClashInfo(
                        "STUDENT_CONFLICT",
                        String.format("%d students have timetable conflicts", conflictsByStudent.size()),
                        conflictsByStudent
                ));
            }
        }
    }

    public List<LectureSchedule> findAlternativeSlots(LectureSchedule proposed,
                                                      List<LectureSchedule> existing,
                                                      Venue preferredVenue,
                                                      Set<DayOfWeek> availableDays) {
        List<LectureSchedule> alternatives = new ArrayList<>();
        long durationMinutes = proposed.getEndTime().toSecondOfDay() / 60 -
                proposed.getStartTime().toSecondOfDay() / 60;

        // Get enrolled students for the course
        Course course = proposed.getCourse();
        List<User> enrolledStudents = enrollmentRepository.findByCourse(course)
                .stream()
                .map(StudentEnrollment::getStudent)
                .toList();

        for (DayOfWeek day : availableDays) {
            for (int hour = 8; hour <= 18; hour++) {
                for (int minute = 0; minute < 60; minute += 30) {
                    LocalTime start = LocalTime.of(hour, minute);
                    LocalTime end = start.plusMinutes(durationMinutes);

                    if (end.getHour() > 18) continue;

                    LectureSchedule alternative = new LectureSchedule();
                    alternative.setCourse(proposed.getCourse());
                    alternative.setVenue(preferredVenue);
                    alternative.setDayOfWeek(day);
                    alternative.setStartTime(start);
                    alternative.setEndTime(end);

                    CSPResult check = detectClashes(alternative, existing, enrolledStudents);

                    if (!check.hasClashes()) {
                        alternatives.add(alternative);
                        if (alternatives.size() >= 5) {
                            return alternatives;
                        }
                    }
                }
            }
        }

        return alternatives;
    }

    private boolean isTimeOverlap(LocalTime start1, LocalTime end1,
                                  LocalTime start2, LocalTime end2) {
        return !(end1.isBefore(start2) || end2.isBefore(start1));
    }

    @Data
    public static class CSPResult {
        private LectureSchedule proposedSchedule;
        private List<ClashInfo> clashes = new ArrayList<>();
        private boolean feasible = true;

        public boolean hasClashes() {
            return !clashes.isEmpty();
        }

        public void addClash(ClashInfo clash) {
            clashes.add(clash);
            feasible = false;
        }
    }

    @Data
    public static class ClashInfo {
        private String type;
        private String message;
        private Object conflictingObject;
        private LocalDateTime detectedAt;

        public ClashInfo(String type, String message, Object conflictingObject) {
            this.type = type;
            this.message = message;
            this.conflictingObject = conflictingObject;
            this.detectedAt = LocalDateTime.now();
        }
    }
}