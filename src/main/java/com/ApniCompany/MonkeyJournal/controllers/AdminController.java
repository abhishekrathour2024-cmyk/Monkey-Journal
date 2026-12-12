package com.ApniCompany.MonkeyJournal.controllers;

import com.ApniCompany.MonkeyJournal.models.JournalEntry;
import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.services.JournalService;
import com.ApniCompany.MonkeyJournal.services.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {
    private final UserService userService;
    private final JournalService journalService;

    public AdminController(UserService userService, JournalService journalService){
        this.userService = userService;
        this.journalService=journalService;
    }

    @GetMapping("/{username}")
    public ResponseEntity<List<JournalEntry>> getAllEntryByUsername(
            @PathVariable String username) {

        User user = userService.findByUsername(username);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                journalService.getAllEntryByUsername(username)
        );
    }


}
