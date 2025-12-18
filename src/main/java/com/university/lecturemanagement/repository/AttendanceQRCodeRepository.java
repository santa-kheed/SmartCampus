package com.university.lecturemanagement.repository;

import com.university.lecturemanagement.model.AttendanceQRCode;
import com.university.lecturemanagement.model.LectureSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceQRCodeRepository extends JpaRepository<AttendanceQRCode, Long> {

    Optional<AttendanceQRCode> findByQrCodeId(String qrCodeId);

    List<AttendanceQRCode> findByLectureScheduleAndIsActiveTrue(LectureSchedule schedule);

    List<AttendanceQRCode> findByExpiresAtBeforeAndIsActiveTrue(LocalDateTime time);

    @Query("SELECT qr FROM AttendanceQRCode qr WHERE qr.lectureSchedule.id = :scheduleId AND qr.isActive = true")
    List<AttendanceQRCode> findActiveByScheduleId(@Param("scheduleId") Long scheduleId);

    @Query("SELECT qr FROM AttendanceQRCode qr WHERE qr.lectureSchedule.course.lecturer.id = :lecturerId AND qr.isActive = true")
    List<AttendanceQRCode> findActiveByLecturerId(@Param("lecturerId") Long lecturerId);

    @Query("SELECT qr FROM AttendanceQRCode qr WHERE qr.lectureSchedule.course.id = :courseId AND qr.isActive = true")
    List<AttendanceQRCode> findActiveByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT qr FROM AttendanceQRCode qr WHERE qr.generatedAt >= :startTime AND qr.generatedAt <= :endTime")
    List<AttendanceQRCode> findByGenerationTimeBetween(@Param("startTime") LocalDateTime startTime,
                                                       @Param("endTime") LocalDateTime endTime);

    long countByIsActiveTrue();

    long countByLectureScheduleId(Long scheduleId);

    @Query("SELECT qr FROM AttendanceQRCode qr WHERE qr.isActive = true AND qr.expiresAt > :currentTime ORDER BY qr.expiresAt ASC")
    List<AttendanceQRCode> findAllActiveAndNotExpired(@Param("currentTime") LocalDateTime currentTime);

    @Query("SELECT qr FROM AttendanceQRCode qr WHERE qr.lectureSchedule.venue.id = :venueId AND qr.isActive = true")
    List<AttendanceQRCode> findActiveByVenueId(@Param("venueId") Long venueId);

    Optional<AttendanceQRCode> findFirstByLectureScheduleIdAndIsActiveTrueOrderByGeneratedAtDesc(Long scheduleId);

    @Query("SELECT COUNT(qr) FROM AttendanceQRCode qr WHERE qr.lectureSchedule.id = :scheduleId AND qr.generatedAt >= :startOfDay AND qr.generatedAt < :endOfDay")
    Long countGeneratedTodayForSchedule(@Param("scheduleId") Long scheduleId,
                                        @Param("startOfDay") LocalDateTime startOfDay,
                                        @Param("endOfDay") LocalDateTime endOfDay);
}