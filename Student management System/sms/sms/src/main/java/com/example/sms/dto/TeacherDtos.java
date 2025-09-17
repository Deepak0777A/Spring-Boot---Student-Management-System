// src/main/java/com/example/sms/dto/TeacherDtos.java
package com.example.sms.dto;

import com.example.sms.model.AttendanceStatus;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public class TeacherDtos {
    public static class UpdateCourseRequest {
        @NotBlank public String title;
        public String description;
        @NotNull @Min(0) @Max(10) public Integer credits;
        public String syllabus;
    }

    public static class AttendanceEntry {
        @NotNull public Long studentId;
        @NotNull public AttendanceStatus status;
    }

    public static class MarkAttendanceRequest {
        @NotNull public LocalDate date;
        @NotEmpty public List<AttendanceEntry> entries;
    }

    public static class GradeEntry {
        @NotNull public Long studentId;
        @NotNull public Double score;
        public String examType;
    }

    public static class UploadGradesRequest {
        @NotEmpty public List<GradeEntry> grades;
    }
}