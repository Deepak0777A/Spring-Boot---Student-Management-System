// src/main/java/com/example/sms/service/StudentServiceUsernameAdapters.java
package com.example.sms.service;

import com.example.sms.dto.StudentDtos;
import com.example.sms.model.Student;
import com.example.sms.model.User;
import com.example.sms.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@Component
public class StudentServiceUsernameAdapters {
    private final StudentService studentService;
    private final UserRepository userRepository;

    public StudentServiceUsernameAdapters(StudentService studentService, UserRepository userRepository) {
        this.studentService = studentService;
        this.userRepository = userRepository;
    }

    private Long userId(String username) {
        User u = userRepository.findByUsername(username).orElseThrow();
        return u.getId();
    }

    public Student getMyProfileByUsername(String username) {
        return studentService.getMyProfile(userId(username));
    }

    public Student updateMyProfileByUsername(String username, StudentDtos.UpdateProfileRequest req) {
        return studentService.updateMyProfile(userId(username), req);
    }

    public java.util.List<com.example.sms.model.Course> myCoursesByUsername(String username) {
        return studentService.myCourses(userId(username));
    }

    public Map<Long, java.util.List<com.example.sms.model.Grade>> myGradesByUsername(String username) {
        return studentService.myGrades(userId(username));
    }

    public java.util.List<com.example.sms.service.StudentService.AttendancePercent> myAttendancePercentByUsername(String username, YearMonth ym) {
        return studentService.myAttendancePercent(userId(username), ym);
    }
}