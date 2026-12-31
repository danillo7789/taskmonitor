package com.example.taskmonitor.service;

import com.example.taskmonitor.errs.CustomError;
import com.example.taskmonitor.model.User;
import com.example.taskmonitor.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    public User register(User user, String role) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (role != null && !role.isEmpty()) {
            user.setRole(role.toUpperCase());
        } else {
            user.setRole("USER");
        }
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean authenticate(String email, String password) {
        return userRepository.findByEmail(email)
                .map(user -> passwordEncoder.matches(password, user.getPassword()))
                .orElse(false);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getUsersMoreThan3() {
        List<User> allUsers = userRepository.findAll();
        if (allUsers.size() < 3) {
            throw new CustomError("Users not up to 3", 400);
        } else {
            return allUsers;
        }
    }

    public Optional<User> getUserById(String id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new CustomError("User not found with id: " + id, 404);
        }
        return user;
    }
}
