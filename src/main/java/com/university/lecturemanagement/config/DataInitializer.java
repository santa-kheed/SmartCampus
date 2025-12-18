package com.university.lecturemanagement.config;

import com.university.lecturemanagement.model.*;
import com.university.lecturemanagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final VenueRepository venueRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        Department csDept = createDepartment("CS", "Computer Science");

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setEmail("admin@university.edu");
        admin.setFullName("System Administrator");
        admin.setRole(User.UserRole.ADMIN);
        admin.setDepartment(csDept);
        userRepository.save(admin);

        User lecturer = new User();
        lecturer.setUsername("lecturer1");
        lecturer.setPassword(passwordEncoder.encode("lecturer123"));
        lecturer.setEmail("john.doe@university.edu");
        lecturer.setFullName("Dr. John Doe");
        lecturer.setRole(User.UserRole.LECTURER);
        lecturer.setDepartment(csDept);
        userRepository.save(lecturer);

        User student = new User();
        student.setUsername("student1");
        student.setPassword(passwordEncoder.encode("student123"));
        student.setEmail("jane.smith@university.edu");
        student.setFullName("Jane Smith");
        student.setRole(User.UserRole.STUDENT);
        student.setDepartment(csDept);
        userRepository.save(student);

        Course course1 = new Course();
        course1.setCourseCode("CS101");
        course1.setCourseName("Introduction to Programming");
        course1.setCreditHours(3);
        course1.setDepartment(csDept);
        course1.setLecturer(lecturer);
        courseRepository.save(course1);

        Venue venue1 = new Venue();
        venue1.setCode("LHA");
        venue1.setName("Lecture Hall A");
        venue1.setType(Venue.VenueType.LECTURE_HALL);
        venue1.setCapacity(200);
        venue1.setLatitude(40.7128);
        venue1.setLongitude(-74.0060);
        venue1.setStatus(Venue.VenueStatus.VACANT);
        venueRepository.save(venue1);
    }

    private Department createDepartment(String code, String name) {
        Department dept = new Department();
        dept.setCode(code);
        dept.setName(name);
        return departmentRepository.save(dept);
    }
}