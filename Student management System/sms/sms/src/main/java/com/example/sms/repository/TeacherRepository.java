// src/main/java/com/example/sms/repository/TeacherRepository.java
package com.example.sms.repository;

import com.example.sms.model.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByUser_Id(Long userId);
    Optional<Teacher> findByUser_Username(String username);

    @Query("select t from Teacher t " +
            "where (:name is null or lower(t.fullName) like lower(concat('%', :name, '%'))) " +
            "and (:department is null or lower(t.department) = lower(:department))")
    Page<Teacher> search(@Param("name") String name,
                         @Param("department") String department,
                         Pageable pageable);
}