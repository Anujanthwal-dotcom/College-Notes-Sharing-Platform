package com.notesbuddy.service;

import com.notesbuddy.entity.Course;
import com.notesbuddy.repository.CourseRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;

    public Course saveCourse(String courseName) {
        return courseRepository.findByCourseIgnoreCase(courseName)
                .orElseGet(() -> {
                    Course course = new Course();
                    course.setCourse(courseName);
                    return courseRepository.save(course);
                });
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }
}
