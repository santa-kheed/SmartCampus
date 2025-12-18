package com.university.lecturemanagement.repository;

import com.university.lecturemanagement.model.Venue;
import com.university.lecturemanagement.model.VenueBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VenueBookingRepository extends JpaRepository<VenueBooking, Long> {

    List<VenueBooking> findByVenueAndStartTimeBetween(Venue venue, LocalDateTime start, LocalDateTime end);

    List<VenueBooking> findByBookedById(Long userId);

    @Query("SELECT b FROM VenueBooking b WHERE b.venue.id = :venueId AND b.status = 'ACTIVE'")
    List<VenueBooking> findActiveBookingsByVenueId(@Param("venueId") Long venueId);

    @Query("SELECT b FROM VenueBooking b WHERE b.venue.id = :venueId AND " +
            "((b.startTime <= :endTime AND b.endTime >= :startTime) AND b.status = 'ACTIVE')")
    List<VenueBooking> findConflictingBookings(@Param("venueId") Long venueId,
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);

    @Query("SELECT b FROM VenueBooking b WHERE b.bookedBy.id = :userId AND b.startTime >= :startDate AND b.startTime <= :endDate")
    List<VenueBooking> findByUserIdAndDateRange(@Param("userId") Long userId,
                                                @Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate);

    @Query("SELECT b FROM VenueBooking b WHERE b.startTime >= :startDate AND b.startTime <= :endDate AND b.status = 'ACTIVE'")
    List<VenueBooking> findActiveBookingsInDateRange(@Param("startDate") LocalDateTime startDate,
                                                     @Param("endDate") LocalDateTime endDate);

    long countByVenueIdAndStatus(Long venueId, VenueBooking.BookingStatus status);

    @Query("SELECT b FROM VenueBooking b WHERE b.status = :status AND b.endTime < :currentTime")
    List<VenueBooking> findCompletedBookings(@Param("status") VenueBooking.BookingStatus status,
                                             @Param("currentTime") LocalDateTime currentTime);
}