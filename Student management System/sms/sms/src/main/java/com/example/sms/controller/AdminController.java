// src/main/java/com/example/sms/controller/AdminController.java
package com.example.sms.controller;

import com.example.sms.dto.AdminDtos;
import com.example.sms.model.*;
import com.example.sms.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Teacher management
    @PostMapping("/teachers")
    public Long createTeacher(@Valid @RequestBody AdminDtos.CreateTeacherRequest req) {
        return adminService.createTeacher(req);
    }

    @GetMapping("/teachers")
    public Page<Teacher> listTeachers(@RequestParam(required = false) String name,
                                      @RequestParam(required = false) String department,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size) {
        return adminService.listTeachers(name, department, PageRequest.of(page, size));
    }

    @DeleteMapping("/teachers/{id}")
    public void deleteTeacher(@PathVariable Long id) {
        adminService.deleteTeacher(id);
    }

    // Student management
    @PostMapping("/students")
    public Long createStudent(@Valid @RequestBody AdminDtos.CreateStudentRequest req) {
        return adminService.createStudent(req);
    }

    @GetMapping("/students")
    public Page<Student> listStudents(@RequestParam(required = false) String name,
                                      @RequestParam(required = false) String rollNumber,
                                      @RequestParam(required = false) String department,
                                      @RequestParam(required = false) Integer year,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size) {
        return adminService.listStudents(name, rollNumber, department, year, PageRequest.of(page, size));
    }

    @DeleteMapping("/students/{id}")
    public void deleteStudent(@PathVariable Long id) {
        adminService.deleteStudent(id);
    }

    // Courses
    @PostMapping("/courses")
    public Long createCourse(@Valid @RequestBody AdminDtos.CourseRequest req) {
        return adminService.createCourse(req);
    }

    @PutMapping("/courses/{id}")
    public void updateCourse(@PathVariable Long id, @Valid @RequestBody AdminDtos.CourseRequest req) {
        adminService.updateCourse(id, req);
    }

    @GetMapping("/courses")
    public Page<Course> listCourses(@RequestParam(required = false) String q,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return adminService.listCourses(q, PageRequest.of(page, size));
    }

    @DeleteMapping("/courses/{id}")
    public void deleteCourse(@PathVariable Long id) {
        adminService.deleteCourse(id);
    }

    @PostMapping("/courses/{courseId}/assign-teacher")
    public void assignTeacher(@PathVariable Long courseId, @Valid @RequestBody AdminDtos.AssignTeacherRequest req) {
        adminService.assignTeacherToCourse(courseId, req.teacherId);
    }

    @PostMapping("/courses/{courseId}/assign-students")
    public void assignStudents(@PathVariable Long courseId, @Valid @RequestBody AdminDtos.AssignStudentsRequest req) {
        adminService.assignStudentsToCourse(courseId, req.studentIds);
    }
}