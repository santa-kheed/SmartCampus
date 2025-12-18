package com.university.lecturemanagement.service;

import com.university.lecturemanagement.model.*;
import com.university.lecturemanagement.repository.LectureScheduleRepository;
import com.university.lecturemanagement.repository.VenueRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VenueTrackerService {

    private final VenueRepository venueRepository;
    private final LectureScheduleRepository scheduleRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public void updateVenueStatus(Long venueId, Venue.VenueStatus status) {
        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new RuntimeException("Venue not found"));

        venue.setStatus(status);
        venueRepository.save(venue);

        messagingTemplate.convertAndSend("/topic/venue-status",
                new VenueStatusUpdate(venueId, status, LocalDateTime.now()));
    }

    @Scheduled(fixedRate = 60000)
    public void autoUpdateVenueStatuses() {
        List<Venue> allVenues = venueRepository.findAll();
        LocalDateTime now = LocalDateTime.now();
        DayOfWeek today = now.getDayOfWeek();
        LocalTime currentTime = now.toLocalTime();

        for (Venue venue : allVenues) {
            Venue.VenueStatus newStatus = determineVenueStatus(venue, today, currentTime);
            if (!venue.getStatus().equals(newStatus)) {
                venue.setStatus(newStatus);
                venueRepository.save(venue);

                messagingTemplate.convertAndSend("/topic/venue-status",
                        new VenueStatusUpdate(venue.getId(), newStatus, now));
            }
        }
    }

    private Venue.VenueStatus determineVenueStatus(Venue venue, DayOfWeek day, LocalTime time) {
        List<LectureSchedule> activeSchedules = scheduleRepository
                .findByVenueAndDayOfWeekAndIsActiveTrue(venue, day);

        for (LectureSchedule schedule : activeSchedules) {
            if (isTimeWithin(time, schedule.getStartTime(), schedule.getEndTime())) {
                return Venue.VenueStatus.OCCUPIED;
            }
        }

        return Venue.VenueStatus.VACANT;
    }

    private boolean isTimeWithin(LocalTime checkTime, LocalTime startTime, LocalTime endTime) {
        return !checkTime.isBefore(startTime) && !checkTime.isAfter(endTime);
    }

    @Data
    @RequiredArgsConstructor
    public static class VenueStatusUpdate {
        private final Long venueId;
        private final Venue.VenueStatus status;
        private final LocalDateTime timestamp;
    }
}