package com.university.lecturemanagement.exception;

import com.university.lecturemanagement.model.LectureSchedule;
import lombok.Getter;
import java.util.List;

@Getter
public class ScheduleConflictException extends RuntimeException {
    private final List<LectureSchedule> conflictingSchedules;
    private final List<LectureSchedule> alternativeSlots;

    public ScheduleConflictException(String message,
                                     List<LectureSchedule> conflictingSchedules,
                                     List<LectureSchedule> alternativeSlots) {
        super(message);
        this.conflictingSchedules = conflictingSchedules;
        this.alternativeSlots = alternativeSlots;
    }
}