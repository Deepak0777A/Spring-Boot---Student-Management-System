// src/main/java/com/example/sms/model/Grade.java
package com.example.sms.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "grades", indexes = {
        @Index(name = "idx_grades_enrollment", columnList = "enrollment_id")
})
public class Grade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "enrollment_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_grades_enrollment"))
    private Enrollment enrollment;

    private Double score;

    @Column(length = 50)
    private String examType; // e.g., Midterm, Final, Assignment

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() {
        return id;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(Enrollment enrollment) {
        this.enrollment = enrollment;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getExamType() {
        return examType;
    }

    public void setExamType(String examType) {
        this.examType = examType == null ? null : examType.trim();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}