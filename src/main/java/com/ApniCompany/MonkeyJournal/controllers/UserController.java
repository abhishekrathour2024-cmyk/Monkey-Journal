
package com.ApniCompany.MonkeyJournal.controllers;

import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.services.UserService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.bson.types.ObjectId;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get currently authenticated username.
    private String getCurrentUsername() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            return null;
        }

        return authentication.getName();
    }

    // Get current authenticated user.
    @GetMapping
    public ResponseEntity<User> getUserByUsername() {

        String username = getCurrentUsername();

        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userService.findByUsername(username);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(user);
    }

    // Get current user by ID, only if the ID belongs to them.
    @GetMapping("/id/{id}")
    public ResponseEntity<User> getUserByUserId(@PathVariable String id) {

        if (!ObjectId.isValid(id)) {
            return ResponseEntity.badRequest().build();
        }

        ObjectId objectId = new ObjectId(id);

        String username = getCurrentUsername();

        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userService.getUserByUserId(objectId);

        if (user == null || !username.equals(user.getUsername())) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(user);
    }

    // Update current user.
    @PutMapping
    public ResponseEntity<User> updateUserByUsername(
            @RequestBody User updatedUser) {

        String username = getCurrentUsername();

        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User userInDb = userService.findByUsername(username);

        if (userInDb == null) {
            return ResponseEntity.notFound().build();
        }

        User savedUser =
                userService.updateUserByUsername(updatedUser, userInDb);

        if (savedUser == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(savedUser);
    }

    // Delete current user.
    @DeleteMapping
    public ResponseEntity<Void> deleteUserByUsername() {

        String username = getCurrentUsername();

        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userService.findByUsername(username);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        userService.deleteUserByUsername(user, username);

        return ResponseEntity.noContent().build();
    }
}
