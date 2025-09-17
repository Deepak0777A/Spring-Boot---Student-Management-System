// src/main/java/com/example/sms/repository/GradeRepository.java
package com.example.sms.repository;

import com.example.sms.model.Grade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByEnrollment_Student_IdAndEnrollment_Course_Id(Long studentId, Long courseId);
    List<Grade> findByEnrollment_Student_Id(Long studentId);
    List<Grade> findByEnrollment_Course_Id(Long courseId);
}