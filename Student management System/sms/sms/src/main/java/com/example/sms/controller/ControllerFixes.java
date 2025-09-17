// src/main/java/com/example/sms/controller/ControllerFixes.java
// NOTE: Small utility to expose username-based adapters for Student and Teacher,
// keeping controllers simple without custom security principals.
package com.example.sms.controller;

import com.example.sms.service.StudentServiceUsernameAdapters;
import com.example.sms.service.TeacherService;
import com.example.sms.repository.UserRepository;
import com.example.sms.model.User;
import org.springframework.stereotype.Component;

@Component
class ControllerFixes {
    final StudentServiceUsernameAdapters studentAdapters;
    final TeacherService teacherService;
    final UserRepository userRepository;

    ControllerFixes(StudentServiceUsernameAdapters studentAdapters, TeacherService teacherService, UserRepository userRepository) {
        this.studentAdapters = studentAdapters;
        this.teacherService = teacherService;
        this.userRepository = userRepository;
    }

    Long userIdFromUsername(String username) {
        User u = userRepository.findByUsername(username).orElseThrow();
        return u.getId();
    }
}