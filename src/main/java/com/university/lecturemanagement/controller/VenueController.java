package com.university.lecturemanagement.controller;

import com.university.lecturemanagement.model.Venue;
import com.university.lecturemanagement.service.VenueTrackerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/venues")
@RequiredArgsConstructor
public class VenueController {

    private final VenueTrackerService venueTrackerService;

    @GetMapping("/available")
    public ResponseEntity<List<Venue>> getAvailableVenues() {
        return ResponseEntity.ok(List.of());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateVenueStatus(
            @PathVariable Long id,
            @RequestParam Venue.VenueStatus status) {
        try {
            venueTrackerService.updateVenueStatus(id, status);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}