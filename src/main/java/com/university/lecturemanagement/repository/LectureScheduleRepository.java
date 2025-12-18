package com.university.lecturemanagement.repository;

import com.university.lecturemanagement.model.LectureSchedule;
import com.university.lecturemanagement.model.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.DayOfWeek;
import java.util.List;

@Repository
public interface LectureScheduleRepository extends JpaRepository<LectureSchedule, Long> {
    List<LectureSchedule> findByVenueAndDayOfWeekAndIsActiveTrue(Venue venue, DayOfWeek day);
    List<LectureSchedule> findByCourseIdAndIsActiveTrue(Long courseId);

    @Query("SELECT ls FROM LectureSchedule ls WHERE ls.course.lecturer.id = :lecturerId AND ls.isActive = true")
    List<LectureSchedule> findByLecturerId(@Param("lecturerId") Long lecturerId);
}