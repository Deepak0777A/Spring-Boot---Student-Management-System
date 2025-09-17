// src/main/java/com/example/sms/repository/StudentRepository.java
package com.example.sms.repository;

import com.example.sms.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser_Id(Long userId);
    Optional<Student> findByUser_Username(String username);
    Optional<Student> findByRollNumber(String rollNumber);

    @Query("select s from Student s " +
            "where (:name is null or lower(s.fullName) like lower(concat('%', :name, '%'))) " +
            "and (:rollNumber is null or lower(s.rollNumber) like lower(concat('%', :rollNumber, '%'))) " +
            "and (:department is null or lower(s.department) = lower(:department)) " +
            "and (:year is null or s.year = :year)")
    Page<Student> search(@Param("name") String name,
                         @Param("rollNumber") String rollNumber,
                         @Param("department") String department,
                         @Param("year") Integer year,
                         Pageable pageable);

    List<Student> findByIdIn(List<Long> ids);
}