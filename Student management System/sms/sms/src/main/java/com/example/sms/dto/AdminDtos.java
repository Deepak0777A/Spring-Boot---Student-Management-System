// src/main/java/com/example/sms/dto/AdminDtos.java
package com.example.sms.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public class AdminDtos {

    public static class CreateTeacherRequest {
        @NotBlank @Email public String username;
        @NotBlank @Size(min = 6, max = 100) public String password;
        @NotBlank public String fullName;
        @NotBlank public String department;
        public String title;
    }

    public static class CreateStudentRequest {
        @NotBlank @Email public String username;
        @NotBlank @Size(min = 6, max = 100) public String password;
        @NotBlank public String fullName;
        @NotBlank public String rollNumber;
        @NotBlank public String department;
        @NotNull @Min(1) @Max(5) public Integer year;
        public String phone;
        public String address;
    }

    public static class CourseRequest {
        @NotBlank public String code;
        @NotBlank public String title;
        public String description;
        @NotNull @Min(0) @Max(10) public Integer credits;
        public String syllabus;
        public Long teacherId; // optional at create
    }

    public static class AssignTeacherRequest {
        @NotNull public Long teacherId;
    }

    public static class AssignStudentsRequest {
        @NotEmpty public List<Long> studentIds;
    }
}