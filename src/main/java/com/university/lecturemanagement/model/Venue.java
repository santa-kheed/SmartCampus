package com.university.lecturemanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "venues")
@Data
public class Venue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private VenueType type;

    private int capacity;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false)
    private VenueStatus status = VenueStatus.VACANT;

    @OneToMany(mappedBy = "venue")
    private Set<LectureSchedule> schedules = new HashSet<>();

    public enum VenueType {
        LECTURE_HALL, LABORATORY, SEMINAR_ROOM, AUDITORIUM
    }

    public enum VenueStatus {
        VACANT, OCCUPIED, MAINTENANCE, RESERVED
    }
}