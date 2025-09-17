// src/main/java/com/example/sms/dto/AuthDtos.java
package com.example.sms.dto;

import jakarta.validation.constraints.*;

public class AuthDtos {

    public static class RegisterStudentRequest {
        @NotBlank
        @Email
        public String username;

        @NotBlank
        @Size(min = 6, max = 100)
        public String password;

        @NotBlank
        public String fullName;

        @NotBlank
        public String rollNumber;

        @NotBlank
        public String department;

        @NotNull
        @Min(1)
        @Max(5)
        public Integer year;
    }

    public static class ChangePasswordRequest {
        @NotBlank
        public String oldPassword;

        @NotBlank
        @Size(min = 6, max = 100)
        public String newPassword;
    }

    public static class AuthMeResponse {
        public Long userId;
        public String username;
        public String role;
        public Long studentId;
        public Long teacherId;
        public String displayName;
    }
}