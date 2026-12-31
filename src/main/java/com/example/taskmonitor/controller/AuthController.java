package com.example.taskmonitor.controller;

import com.example.taskmonitor.dto.LoginRequest;
import com.example.taskmonitor.dto.SignupRequest;
import com.example.taskmonitor.dto.UserResponse;
import com.example.taskmonitor.errs.CustomError;
import com.example.taskmonitor.model.User;
import com.example.taskmonitor.service.JwtService;
import com.example.taskmonitor.service.UserService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final JwtService  jwtService;
    private final UserService userService;

    public AuthController(JwtService jwtService, UserService userService) {
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request, @RequestParam(required = false) String role) {
        if (request.password().length() < 7) {
            throw new CustomError("Password must be at least 7 characters", 400);
        }
        if (userService.findByEmail(request.email()).isPresent()) {
            throw new CustomError("Email already in use", 400);
        }
        User newUser = new User();
        newUser.setFullName(request.fullName());
        newUser.setEmail(request.email());
        newUser.setPassword(request.password());

        User createdUser = userService.register(newUser, role);
        return ResponseEntity.ok(UserResponse.from(createdUser));
    }


    @PostMapping("/login")
    //the request body gets converted to the User object using Jackson library
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        boolean ok = userService.authenticate(request.email(), request.password());
        if (!ok) {
            throw new CustomError("Invalid credentials", 401);
        }

        User user = userService.findByEmail(request.email())
                .orElseThrow(() -> new CustomError("User could not be found", 404));

        String token = jwtService.generateToken(
                "accessToken",
                user.getEmail(),
                user.getRole()
        );
        String refreshToken = jwtService.generateToken(
                "refreshToken",
                user.getEmail(),
                user.getRole()
        );

        ResponseCookie tokenCookie = ResponseCookie.from("accessToken", token)
                .httpOnly(true)
                .secure(true) // only send over HTTPS
                .path("/")
                .maxAge(15 * 60) // 15 min
                .sameSite("Strict")
                .build();

        ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(24 * 60 * 60) // 1 day
                .sameSite("Strict")
                .build();

        return ResponseEntity.ok()
                .header("Set-Cookie", tokenCookie.toString())
                .header("Set-Cookie", refreshCookie.toString())
                .body(Map.of("success", true, "message", "Login successful", "user", UserResponse.from(user)));
    }


}
