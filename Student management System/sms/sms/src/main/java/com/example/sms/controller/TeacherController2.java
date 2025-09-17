// src/main/java/com/example/sms/controller/TeacherController2.java
package com.example.sms.controller;

import com.example.sms.dto.TeacherDtos;
import com.example.sms.model.Attendance;
import com.example.sms.model.Course;
import com.example.sms.model.Grade;
import com.example.sms.service.TeacherService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher2")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherController2 {
    private final TeacherService teacherService;
    private final ControllerFixes helpers;

    public TeacherController2(TeacherService teacherService, ControllerFixes helpers) {
        this.teacherService = teacherService;
        this.helpers = helpers;
    }

    @GetMapping("/courses")
    public List<Course> myCourses(Authentication auth) {
        return teacherService.listOwnCourses(helpers.userIdFromUsername(auth.getName()));
    }

    @PutMapping("/courses/{courseId}")
    public void updateCourse(Authentication auth, @PathVariable Long courseId, @Valid @RequestBody TeacherDtos.UpdateCourseRequest req) {
        teacherService.updateCourse(helpers.userIdFromUsername(auth.getName()), courseId, req);
    }

    @PostMapping("/courses/{courseId}/assign-students")
    public void assignStudents(Authentication auth, @PathVariable Long courseId, @RequestBody List<Long> studentIds) {
        teacherService.assignStudents(helpers.userIdFromUsername(auth.getName()), courseId, studentIds);
    }

    @PostMapping("/courses/{courseId}/attendance")
    public void markAttendance(Authentication auth, @PathVariable Long courseId, @Valid @RequestBody TeacherDtos.MarkAttendanceRequest req) {
        teacherService.markAttendance(helpers.userIdFromUsername(auth.getName()), courseId, req);
    }

    @PostMapping("/courses/{courseId}/grades")
    public void uploadGrades(Authentication auth, @PathVariable Long courseId, @Valid @RequestBody TeacherDtos.UploadGradesRequest req) {
        teacherService.uploadGrades(helpers.userIdFromUsername(auth.getName()), courseId, req);
    }

    @GetMapping("/courses/{courseId}/attendance")
    public Map<Long, List<Attendance>> viewAttendance(Authentication auth, @PathVariable Long courseId) {
        return teacherService.viewAttendanceByCourse(helpers.userIdFromUsername(auth.getName()), courseId);
    }

    @GetMapping("/courses/{courseId}/grades")
    public Map<Long, List<Grade>> viewGrades(Authentication auth, @PathVariable Long courseId) {
        return teacherService.viewGradesByCourse(helpers.userIdFromUsername(auth.getName()), courseId);
    }
}