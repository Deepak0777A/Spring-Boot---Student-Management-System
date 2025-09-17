// src/main/java/com/example/sms/controller/CourseController.java
package com.example.sms.controller;

import com.example.sms.model.Course;
import com.example.sms.repository.CourseRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseRepository courseRepository;
    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @GetMapping("/public")
    public List<Course> listPublic() {
        return courseRepository.findAll();
    }
}