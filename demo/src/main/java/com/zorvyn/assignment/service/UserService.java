package com.zorvyn.assignment.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.zorvyn.assignment.Enums.Role;
import com.zorvyn.assignment.Enums.Status;
import com.zorvyn.assignment.Repositories.UserRepository;
import com.zorvyn.assignment.entity.User;


//basic service for user crud operation
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User with ID " + id + " not found"));
    }

    public User createUser(User req) {
        if (req.getEmail() == null || req.getEmail().isBlank()) {
            throw new RuntimeException("Email is required");
        }

        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new RuntimeException("Password is required");
        }

        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(req.getRole() != null ? req.getRole() : Role.VIEWER);
        user.setStatus(req.getStatus() != null ? req.getStatus() : Status.ACTIVE);

        return userRepository.save(user);
    }

    public User updateUser(Long id, User req) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User with ID " + id + " not found"));

        if (req.getEmail() != null && !req.getEmail().equals(existing.getEmail())) {
            if (userRepository.findByEmail(req.getEmail()).isPresent()) {
                throw new RuntimeException("Email already exists");
            }
            existing.setEmail(req.getEmail());
        }

        if (req.getName() != null) {
            existing.setName(req.getName());
        }
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(req.getPassword()));
        }
        if (req.getRole() != null) {
            existing.setRole(req.getRole());
        }
        if (req.getStatus() != null) {
            existing.setStatus(req.getStatus());
        }

        return userRepository.save(existing);
    }

    public User deactivateUser(Long id) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User with ID " + id + " not found"));

        existing.setStatus(Status.INACTIVE);
        return userRepository.save(existing);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User with ID " + id + " not found");
        }
        userRepository.deleteById(id);
    }
}
