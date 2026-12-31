package com.example.taskmonitor.controller;

import com.example.taskmonitor.errs.CustomError;
import com.example.taskmonitor.model.User;
import com.example.taskmonitor.repository.UserRepository;
import com.example.taskmonitor.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admins")
public class AdminController {
    private final UserRepository userRepository;

    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("")
    public ResponseEntity<?> getAdmins() {
        try {
            List<User> admins = userRepository.findAllAdmins();
            return ResponseEntity
                    .ok()
                    .body(admins);
        } catch (RuntimeException ex) {
            throw new CustomError(ex.getMessage(), 500);
        }
    }
}
