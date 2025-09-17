// src/main/java/com/example/sms/service/AdminService.java
package com.example.sms.service;

import com.example.sms.dto.AdminDtos;
import com.example.sms.model.*;
import com.example.sms.repository.*;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository,
                        StudentRepository studentRepository,
                        TeacherRepository teacherRepository,
                        CourseRepository courseRepository,
                        EnrollmentRepository enrollmentRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Long createTeacher(AdminDtos.CreateTeacherRequest req) {
        if (userRepository.existsByUsername(req.username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        User u = new User();
        u.setUsername(req.username);
        u.setPassword(passwordEncoder.encode(req.password));
        u.setRole(Role.TEACHER);
        u.setEnabled(true);
        userRepository.save(u);

        Teacher t = new Teacher();
        t.setUser(u);
        t.setFullName(req.fullName);
        t.setDepartment(req.department);
        t.setTitle(req.title);
        teacherRepository.save(t);

        return t.getId();
    }

    @Transactional
    public Long createStudent(AdminDtos.CreateStudentRequest req) {
        if (userRepository.existsByUsername(req.username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        User u = new User();
        u.setUsername(req.username);
        u.setPassword(passwordEncoder.encode(req.password));
        u.setRole(Role.STUDENT);
        u.setEnabled(true);
        userRepository.save(u);

        Student s = new Student();
        s.setUser(u);
        s.setFullName(req.fullName);
        s.setRollNumber(req.rollNumber);
        s.setDepartment(req.department);
        s.setYear(req.year);
        s.setPhone(req.phone);
        s.setAddress(req.address);
        studentRepository.save(s);

        return s.getId();
    }

    @Transactional
    public Long createCourse(AdminDtos.CourseRequest req) {
        if (courseRepository.findByCode(req.code.trim().toUpperCase()).isPresent()) {
            throw new IllegalArgumentException("Course code already exists");
        }
        Course c = new Course();
        c.setCode(req.code);
        c.setTitle(req.title);
        c.setDescription(req.description);
        c.setCredits(req.credits);
        c.setSyllabus(req.syllabus);
        if (req.teacherId != null) {
            Teacher t = teacherRepository.findById(req.teacherId).orElseThrow();
            c.setTeacher(t);
        }
        courseRepository.save(c);
        return c.getId();
    }

    @Transactional
    public void updateCourse(Long courseId, AdminDtos.CourseRequest req) {
        Course c = courseRepository.findById(courseId).orElseThrow();
        if (!c.getCode().equalsIgnoreCase(req.code)) {
            if (courseRepository.findByCode(req.code.trim().toUpperCase()).isPresent()) {
                throw new IllegalArgumentException("Course code already exists");
            }
            c.setCode(req.code);
        }
        c.setTitle(req.title);
        c.setDescription(req.description);
        c.setCredits(req.credits);
        c.setSyllabus(req.syllabus);
        if (req.teacherId != null) {
            Teacher t = teacherRepository.findById(req.teacherId).orElseThrow();
            c.setTeacher(t);
        } else {
            c.setTeacher(null);
        }
        courseRepository.save(c);
    }

    @Transactional
    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }

    @Transactional
    public void assignTeacherToCourse(Long courseId, Long teacherId) {
        Course c = courseRepository.findById(courseId).orElseThrow();
        Teacher t = teacherRepository.findById(teacherId).orElseThrow();
        c.setTeacher(t);
        courseRepository.save(c);
    }

    @Transactional
    public void assignStudentsToCourse(Long courseId, List<Long> studentIds) {
        Course c = courseRepository.findById(courseId).orElseThrow();
        List<Student> students = studentRepository.findByIdIn(studentIds);
        for (Student s : students) {
            enrollmentRepository.findByStudent_IdAndCourse_Id(s.getId(), courseId)
                    .orElseGet(() -> {
                        Enrollment e = new Enrollment();
                        e.setStudent(s);
                        e.setCourse(c);
                        return enrollmentRepository.save(e);
                    });
        }
    }

    public Page<Student> listStudents(String name, String roll, String dept, Integer year, Pageable pageable) {
        return studentRepository.search(emptyToNull(name), emptyToNull(roll), emptyToNull(dept), year, pageable);
    }

    public Page<Teacher> listTeachers(String name, String dept, Pageable pageable) {
        return teacherRepository.search(emptyToNull(name), emptyToNull(dept), pageable);
    }

    public Page<Course> listCourses(String q, Pageable pageable) {
        return courseRepository.search(emptyToNull(q), pageable);
    }

    private String emptyToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    @Transactional
    public void deleteStudent(Long studentId) {
        studentRepository.deleteById(studentId);
    }

    @Transactional
    public void deleteTeacher(Long teacherId) {
        teacherRepository.deleteById(teacherId);
    }
}