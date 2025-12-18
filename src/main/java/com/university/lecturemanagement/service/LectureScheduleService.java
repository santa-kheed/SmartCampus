package com.university.lecturemanagement.service;

import com.university.lecturemanagement.csp.TimetableConstraintSolver;
import com.university.lecturemanagement.model.LectureSchedule;
import com.university.lecturemanagement.repository.LectureScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LectureScheduleService {

    private final LectureScheduleRepository scheduleRepository;
    private final TimetableConstraintSolver constraintSolver;

    public List<LectureSchedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    public LectureSchedule getScheduleById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
    }

    public LectureSchedule createSchedule(LectureSchedule schedule) {
        schedule.setCreatedAt(LocalDateTime.now());
        schedule.setUpdatedAt(LocalDateTime.now());
        return scheduleRepository.save(schedule);
    }

    public LectureSchedule updateSchedule(Long id, LectureSchedule scheduleDetails) {
        LectureSchedule schedule = getScheduleById(id);

        schedule.setCourse(scheduleDetails.getCourse());
        schedule.setVenue(scheduleDetails.getVenue());
        schedule.setDayOfWeek(scheduleDetails.getDayOfWeek());
        schedule.setStartTime(scheduleDetails.getStartTime());
        schedule.setEndTime(scheduleDetails.getEndTime());
        schedule.setActive(scheduleDetails.isActive());
        schedule.setAdhoc(scheduleDetails.isAdhoc());
        schedule.setUpdatedAt(LocalDateTime.now());

        return scheduleRepository.save(schedule);
    }

    public void deleteSchedule(Long id) {
        scheduleRepository.deleteById(id);
    }

    public List<LectureSchedule> getSchedulesByVenue(Long venueId) {
        return scheduleRepository.findAll().stream()
                .filter(schedule -> schedule.getVenue().getId().equals(venueId))
                .toList();
    }

    public List<LectureSchedule> getSchedulesByCourse(Long courseId) {
        return scheduleRepository.findByCourseIdAndIsActiveTrue(courseId);
    }

    public List<LectureSchedule> getSchedulesByLecturer(Long lecturerId) {
        return scheduleRepository.findByLecturerId(lecturerId);
    }

    public void toggleScheduleStatus(Long id) {
        LectureSchedule schedule = getScheduleById(id);
        schedule.setActive(!schedule.isActive());
        schedule.setUpdatedAt(LocalDateTime.now());
        scheduleRepository.save(schedule);
    }
}