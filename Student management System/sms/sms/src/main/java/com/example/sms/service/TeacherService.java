// src/main/java/com/example/sms/service/TeacherService.java
package com.example.sms.service;

import com.example.sms.dto.TeacherDtos;
import com.example.sms.model.*;
import com.example.sms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final GradeRepository gradeRepository;

    public TeacherService(TeacherRepository teacherRepository,
                          CourseRepository courseRepository,
                          StudentRepository studentRepository,
                          EnrollmentRepository enrollmentRepository,
                          AttendanceRepository attendanceRepository,
                          GradeRepository gradeRepository) {
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.gradeRepository = gradeRepository;
    }

    public List<Course> listOwnCourses(Long teacherUserId) {
        Teacher t = teacherRepository.findByUser_Id(teacherUserId).orElseThrow();
        return courseRepository.findByTeacher_Id(t.getId());
    }

    @Transactional
    public void updateCourse(Long teacherUserId, Long courseId, TeacherDtos.UpdateCourseRequest req) {
        Teacher t = teacherRepository.findByUser_Id(teacherUserId).orElseThrow();
        Course c = courseRepository.findById(courseId).orElseThrow();
        if (c.getTeacher() == null || !Objects.equals(c.getTeacher().getId(), t.getId())) {
            throw new IllegalArgumentException("Not your course");
        }
        c.setTitle(req.title);
        c.setDescription(req.description);
        c.setCredits(req.credits);
        c.setSyllabus(req.syllabus);
        courseRepository.save(c);
    }

    @Transactional
    public void assignStudents(Long teacherUserId, Long courseId, List<Long> studentIds) {
        Teacher t = teacherRepository.findByUser_Id(teacherUserId).orElseThrow();
        Course c = courseRepository.findById(courseId).orElseThrow();
        if (c.getTeacher() == null || !Objects.equals(c.getTeacher().getId(), t.getId())) {
            throw new IllegalArgumentException("Not your course");
        }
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

    @Transactional
    public void markAttendance(Long teacherUserId, Long courseId, TeacherDtos.MarkAttendanceRequest req) {
        Teacher t = teacherRepository.findByUser_Id(teacherUserId).orElseThrow();
        Course c = courseRepository.findById(courseId).orElseThrow();
        if (c.getTeacher() == null || !Objects.equals(c.getTeacher().getId(), t.getId())) {
            throw new IllegalArgumentException("Not your course");
        }

        LocalDate date = req.date;
        // For the date, update or insert for each student
        for (TeacherDtos.AttendanceEntry e : req.entries) {
            Student s = studentRepository.findById(e.studentId).orElseThrow();
            Optional<Attendance> existing = attendanceRepository.findByCourse_IdAndDate(courseId, date).stream()
                    .filter(a -> a.getStudent().getId().equals(s.getId()))
                    .findFirst();
            Attendance a = existing.orElseGet(Attendance::new);
            a.setCourse(c);
            a.setStudent(s);
            a.setDate(date);
            a.setStatus(e.status);
            attendanceRepository.save(a);
        }
    }

    @Transactional
    public void uploadGrades(Long teacherUserId, Long courseId, TeacherDtos.UploadGradesRequest req) {
        Teacher t = teacherRepository.findByUser_Id(teacherUserId).orElseThrow();
        Course c = courseRepository.findById(courseId).orElseThrow();
        if (c.getTeacher() == null || !Objects.equals(c.getTeacher().getId(), t.getId())) {
            throw new IllegalArgumentException("Not your course");
        }

        for (TeacherDtos.GradeEntry ge : req.grades) {
            Enrollment enr = enrollmentRepository.findByStudent_IdAndCourse_Id(ge.studentId, courseId)
                    .orElseThrow(() -> new IllegalArgumentException("Student not enrolled: " + ge.studentId));
            Grade g = new Grade();
            g.setEnrollment(enr);
            g.setScore(ge.score);
            g.setExamType(ge.examType);
            gradeRepository.save(g);
        }
    }

    public Map<Long, List<Attendance>> viewAttendanceByCourse(Long teacherUserId, Long courseId) {
        Teacher t = teacherRepository.findByUser_Id(teacherUserId).orElseThrow();
        Course c = courseRepository.findById(courseId).orElseThrow();
        if (c.getTeacher() == null || !Objects.equals(c.getTeacher().getId(), t.getId())) {
            throw new IllegalArgumentException("Not your course");
        }
        Map<Long, List<Attendance>> map = new HashMap<>();
        List<Enrollment> enrollments = enrollmentRepository.findByCourse_Id(courseId);
        for (Enrollment e : enrollments) {
            map.put(e.getStudent().getId(), attendanceRepository.findByStudent_IdAndCourse_Id(e.getStudent().getId(), courseId));
        }
        return map;
    }

    public Map<Long, List<Grade>> viewGradesByCourse(Long teacherUserId, Long courseId) {
        Teacher t = teacherRepository.findByUser_Id(teacherUserId).orElseThrow();
        Course c = courseRepository.findById(courseId).orElseThrow();
        if (c.getTeacher() == null || !Objects.equals(c.getTeacher().getId(), t.getId())) {
            throw new IllegalArgumentException("Not your course");
        }
        Map<Long, List<Grade>> map = new HashMap<>();
        List<Enrollment> enrollments = enrollmentRepository.findByCourse_Id(courseId);
        for (Enrollment e : enrollments) {
            map.put(e.getStudent().getId(), gradeRepository.findByEnrollment_Student_IdAndEnrollment_Course_Id(e.getStudent().getId(), courseId));
        }
        return map;
    }
}