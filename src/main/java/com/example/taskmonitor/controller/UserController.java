package com.example.taskmonitor.controller;

import com.example.taskmonitor.errs.CustomError;
import com.example.taskmonitor.model.User;
import com.example.taskmonitor.repository.UserRepository;
import com.example.taskmonitor.service.UserService;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    //how to pass in the customError status in the @ResponseStatus
    @GetMapping("")
    public ResponseEntity<?> getUsers() {
        try {
            List<User> users = userService.getAllUsers();
            return ResponseEntity
                    .ok()
                    .body(users);
        } catch (RuntimeException ex) {
            throw new CustomError(ex.getMessage(), 500);
        }
    }

    public ResponseEntity<?> getUsersMoreThan3() {
        try {
            List<User> users = userService.getUsersMoreThan3();
            return ResponseEntity
                    .ok()
                    .body(users);
        } catch (RuntimeException ex) {
            throw new CustomError(ex.getMessage(), 500);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable String id) {
        try {
            Optional<User> user = userService.getUserById(id);
            return ResponseEntity
                    .ok()
                    .body(user);
        } catch (CustomError ex) {
            throw new CustomError(ex.getMessage(), 500);
        }
    }
}
