
package com.ApniCompany.MonkeyJournal.controllers;
import com.ApniCompany.MonkeyJournal.dto.SignupRequest;
import com.ApniCompany.MonkeyJournal.dto.LoginRequest;
import jakarta.validation.Valid;
import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.services.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.AuthenticationException;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/public")
public class PublicController {

    private final UserService userService;

    public PublicController(UserService userService) {
        this.userService = userService;
    }

    // Register a new user
    @PostMapping("/signup")
    public ResponseEntity<String> addNewUser(
            @Valid @RequestBody SignupRequest request) {

        // Check whether username already exists
        User existingUser =
                userService.findByUsername(request.getUsername());

        if (existingUser != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Username already exists");
        }

        // Convert SignupRequest DTO into User entity
        User user = new User();

        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());

        // Save user
        userService.addNewUser(user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("User registered successfully");
    }

    // Login and generate JWT
    // Login and generate JWT
    @PostMapping("/login")
    public ResponseEntity<String> login(
            @Valid @RequestBody LoginRequest request) {

        // Convert LoginRequest DTO into User entity
        User user = new User();

        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());

        try {
            String token = userService.verify(user);

            return ResponseEntity.ok(token);

        } catch (AuthenticationException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password");
        }
    }
}
