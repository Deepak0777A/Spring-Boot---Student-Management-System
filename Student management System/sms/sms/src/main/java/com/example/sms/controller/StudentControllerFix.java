// src/main/java/com/example/sms/controller/StudentControllerFix.java
package com.example.sms.controller;

import com.example.sms.dto.StudentDtos;
import com.example.sms.model.Course;
import com.example.sms.model.Grade;
import com.example.sms.model.Student;
import com.example.sms.service.StudentServiceUsernameAdapters;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentControllerFix {
    private final StudentServiceUsernameAdapters adapters;

    public StudentControllerFix(StudentServiceUsernameAdapters adapters) {
        this.adapters = adapters;
    }

    @GetMapping("/me")
    public Student myProfile(Authentication auth) {
        return adapters.getMyProfileByUsername(auth.getName());
    }

    @PutMapping("/me")
    public Student updateMyProfile(Authentication auth, @Valid @RequestBody StudentDtos.UpdateProfileRequest req) {
        return adapters.updateMyProfileByUsername(auth.getName(), req);
    }

    @GetMapping("/courses")
    public List<Course> myCourses(Authentication auth) {
        return adapters.myCoursesByUsername(auth.getName());
    }

    @GetMapping("/grades")
    public Map<Long, List<Grade>> myGrades(Authentication auth) {
        return adapters.myGradesByUsername(auth.getName());
    }

    @GetMapping("/attendance-percent")
    public List<com.example.sms.service.StudentService.AttendancePercent> myAttendancePercent(Authentication auth,
                                                                                              @RequestParam(required = false) String month) {
        YearMonth ym = month == null || month.isBlank() ? null : YearMonth.parse(month);
        return adapters.myAttendancePercentByUsername(auth.getName(), ym);
    }
}