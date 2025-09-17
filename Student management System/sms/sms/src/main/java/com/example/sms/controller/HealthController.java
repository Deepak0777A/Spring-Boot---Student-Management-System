// src/main/java/com/example/sms/controller/HealthController.java
package com.example.sms.controller;

import org.springframework.web.bind.annotation.*;

@RestController
public class HealthController {
    @GetMapping({"/", "/health"})
    public String health() {
        return "OK";
    }
}