// src/main/java/com/example/sms/service/StudentService.java
package com.example.sms.service;

import com.example.sms.dto.StudentDtos;
import com.example.sms.model.*;
import com.example.sms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StudentService {
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final GradeRepository gradeRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    public StudentService(StudentRepository studentRepository,
                          EnrollmentRepository enrollmentRepository,
                          CourseRepository courseRepository,
                          GradeRepository gradeRepository,
                          AttendanceRepository attendanceRepository,
                          UserRepository userRepository) {
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.gradeRepository = gradeRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
    }

    public Student getMyProfile(Long userId) {
        return studentRepository.findByUser_Id(userId).orElseThrow();
    }

    @Transactional
    public Student updateMyProfile(Long userId, StudentDtos.UpdateProfileRequest req) {
        Student s = studentRepository.findByUser_Id(userId).orElseThrow();
        s.setFullName(req.fullName);
        s.setDepartment(req.department);
        s.setYear(req.year);
        s.setPhone(req.phone);
        s.setAddress(req.address);
        return studentRepository.save(s);
    }

    public List<Course> myCourses(Long userId) {
        Student s = studentRepository.findByUser_Id(userId).orElseThrow();
        List<Enrollment> enrollments = enrollmentRepository.findByStudent_Id(s.getId());
        List<Long> ids = enrollments.stream().map(e -> e.getCourse().getId()).toList();
        if (ids.isEmpty()) return List.of();
        return courseRepository.findAllById(ids);
    }

    public Map<Long, List<Grade>> myGrades(Long userId) {
        Student s = studentRepository.findByUser_Id(userId).orElseThrow();
        List<Grade> all = gradeRepository.findByEnrollment_Student_Id(s.getId());
        return all.stream().collect(Collectors.groupingBy(g -> g.getEnrollment().getCourse().getId()));
    }

    public static class AttendancePercent {
        public Long courseId;
        public double percent;
        public boolean warning; // <75%
    }

    public List<AttendancePercent> myAttendancePercent(Long userId, YearMonth monthOrNull) {
        Student s = studentRepository.findByUser_Id(userId).orElseThrow();
        List<Enrollment> enrollments = enrollmentRepository.findByStudent_Id(s.getId());
        List<AttendancePercent> result = new ArrayList<>();
        LocalDate start;
        LocalDate end;
        if (monthOrNull != null) {
            start = monthOrNull.atDay(1);
            end = monthOrNull.atEndOfMonth();
        } else {
            // overall: use all records range
            start = LocalDate.of(2000, 1, 1);
            end = LocalDate.of(2100, 1, 1);
        }
        for (Enrollment e : enrollments) {
            List<Attendance> recs = attendanceRepository.findByStudent_IdAndCourse_IdAndDateBetween(
                    s.getId(), e.getCourse().getId(), start, end
            );
            long total = recs.size();
            long present = recs.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
            double percent = total == 0 ? 0.0 : (present * 100.0 / total);
            AttendancePercent ap = new AttendancePercent();
            ap.courseId = e.getCourse().getId();
            ap.percent = Math.round(percent * 10.0) / 10.0;
            ap.warning = ap.percent < 75.0;
            result.add(ap);
        }
        return result;
    }
}