// src/main/java/com/example/sms/security/CustomUserDetailsService.java
package com.example.sms.security;

import com.example.sms.model.User;
import com.example.sms.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = userRepository.findByUsername(username.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        String role = "ROLE_" + u.getRole().name();
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getUsername())
                .password(u.getPassword())
                .authorities(List.of(() -> role))
                .accountLocked(!u.isEnabled())
                .disabled(!u.isEnabled())
                .build();
    }
}