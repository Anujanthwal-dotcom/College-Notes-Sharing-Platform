package com.notesbuddy.repository;

import com.notesbuddy.entity.Course;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCourseIgnoreCase(String course);
}
