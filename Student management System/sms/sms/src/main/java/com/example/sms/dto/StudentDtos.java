// src/main/java/com/example/sms/dto/StudentDtos.java
package com.example.sms.dto;

import jakarta.validation.constraints.*;

public class StudentDtos {
    public static class UpdateProfileRequest {
        @NotBlank public String fullName;
        @NotBlank public String department;
        @NotNull @Min(1) @Max(5) public Integer year;
        public String phone;
        public String address;
    }
}