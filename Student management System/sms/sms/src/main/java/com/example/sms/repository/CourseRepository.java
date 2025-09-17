// src/main/java/com/example/sms/repository/CourseRepository.java
package com.example.sms.repository;

import com.example.sms.model.Course;
import com.example.sms.model.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCode(String code);
    List<Course> findByTeacher_Id(Long teacherId);

    @Query("select c from Course c where " +
            "(:q is null or lower(c.title) like lower(concat('%', :q, '%')) or lower(c.code) like lower(concat('%', :q, '%')))")
    Page<Course> search(@Param("q") String q, Pageable pageable);
}