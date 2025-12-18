package com.university.lecturemanagement.repository;

import com.university.lecturemanagement.model.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {
    Optional<Venue> findByCode(String code);
    List<Venue> findByStatus(Venue.VenueStatus status);
    List<Venue> findByType(Venue.VenueType type);
}