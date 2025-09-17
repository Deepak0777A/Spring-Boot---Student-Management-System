// src/main/java/com/example/sms/service/AuthService.java
package com.example.sms.service;

import com.example.sms.dto.AuthDtos;
import com.example.sms.model.*;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.TeacherRepository;
import com.example.sms.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       TeacherRepository teacherRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Long registerStudent(AuthDtos.RegisterStudentRequest req) {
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
        studentRepository.save(s);

        return s.getId();
    }

    public AuthDtos.AuthMeResponse authMe() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User u = userRepository.findByUsername(username).orElseThrow();

        AuthDtos.AuthMeResponse res = new AuthDtos.AuthMeResponse();
        res.userId = u.getId();
        res.username = u.getUsername();
        res.role = u.getRole().name();

        if (u.getRole() == Role.STUDENT) {
            studentRepository.findByUser_Id(u.getId()).ifPresent(s -> {
                res.studentId = s.getId();
                res.displayName = s.getFullName();
            });
        } else if (u.getRole() == Role.TEACHER) {
            teacherRepository.findByUser_Id(u.getId()).ifPresent(t -> {
                res.teacherId = t.getId();
                res.displayName = t.getFullName();
            });
        } else {
            res.displayName = "Administrator";
        }
        return res;
    }

    @Transactional
    public void changePassword(AuthDtos.ChangePasswordRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User u = userRepository.findByUsername(auth.getName()).orElseThrow();
        if (!passwordEncoder.matches(req.oldPassword, u.getPassword())) {
            throw new IllegalArgumentException("Old password does not match");
        }
        u.setPassword(passwordEncoder.encode(req.newPassword));
        userRepository.save(u);
    }
}