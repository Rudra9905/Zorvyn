package com.zorvyn.assignment.Repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zorvyn.assignment.entity.User;


//the interface who handle the database operation for for the User entity using jpa repository.
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}