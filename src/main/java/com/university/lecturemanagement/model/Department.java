package com.university.lecturemanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "departments")
@Data
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "department")
    private Set<User> users = new HashSet<>();

    @OneToMany(mappedBy = "department")
    private Set<Course> courses = new HashSet<>();
}