// src/main/java/com/example/sms/repository/AttendanceRepository.java
package com.example.sms.repository;

import com.example.sms.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByStudent_IdAndCourse_IdAndDateBetween(Long studentId, Long courseId, LocalDate start, LocalDate end);
    List<Attendance> findByStudent_IdAndCourse_Id(Long studentId, Long courseId);
    List<Attendance> findByStudent_Id(Long studentId);
    List<Attendance> findByCourse_IdAndDate(Long courseId, LocalDate date);
}