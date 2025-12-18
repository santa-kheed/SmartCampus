package com.university.lecturemanagement.repository;

import com.university.lecturemanagement.model.AttendanceRecord;
import com.university.lecturemanagement.model.LectureSchedule;
import com.university.lecturemanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    List<AttendanceRecord> findByStudent(User student);
    List<AttendanceRecord> findByLectureSchedule(LectureSchedule schedule);
    boolean existsByStudentAndLectureSchedule(User student, LectureSchedule schedule);
    List<AttendanceRecord> findByMarkedAtBetween(LocalDateTime start, LocalDateTime end);
}