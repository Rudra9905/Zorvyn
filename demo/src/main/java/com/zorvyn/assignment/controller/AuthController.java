package com.zorvyn.assignment.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zorvyn.assignment.Enums.Role;
import com.zorvyn.assignment.Enums.Status;
import com.zorvyn.assignment.Repositories.UserRepository;
import com.zorvyn.assignment.entity.User;
import com.zorvyn.assignment.security.JwtUtil;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepo;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User req) {

        if (req.getEmail() == null || req.getEmail().isBlank())
            throw new RuntimeException("Email is required");

        if (req.getPassword() == null || req.getPassword().isBlank())
            throw new RuntimeException("Password is required");

        if (userRepo.findByEmail(req.getEmail()).isPresent())
            throw new RuntimeException("Email already exists");

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(req.getRole() != null ? req.getRole() : Role.VIEWER);
        user.setStatus(req.getStatus() != null ? req.getStatus() : Status.ACTIVE);

        User savedUser = userRepo.save(user);
        String token = jwtUtil.generateToken(savedUser.getEmail());

        return Map.of(
                "user", savedUser,
                "token", token);
    }

    @PostMapping("/login")
    public String login(@RequestBody User req) {

        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow();

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            // Backward compatibility: migrate old plain-text passwords to BCrypt
            if (user.getPassword().equals(req.getPassword())) {
                user.setPassword(passwordEncoder.encode(req.getPassword()));
                userRepo.save(user);
            } else {
                throw new RuntimeException("Invalid credentials");
            }
        }

        return jwtUtil.generateToken(user.getEmail());
    }
}