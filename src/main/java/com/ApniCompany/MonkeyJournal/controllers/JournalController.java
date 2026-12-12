
package com.ApniCompany.MonkeyJournal.controllers;

import com.ApniCompany.MonkeyJournal.dto.JournalEntryRequest;
import com.ApniCompany.MonkeyJournal.models.JournalEntry;
import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.services.JournalService;
import com.ApniCompany.MonkeyJournal.services.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/journal")
@SecurityRequirement(name = "bearerAuth")
public class JournalController {

    private final UserService userService;
    private final JournalService journalService;

    public JournalController(
            UserService userService,
            JournalService journalService) {

        this.userService = userService;
        this.journalService = journalService;
    }

    // Get currently authenticated username
    private String getCurrentUsername() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            return null;
        }

        return authentication.getName();
    }

    // Get all journal entries for the authenticated user by user ID
    @GetMapping("/uid/{id}")
    public ResponseEntity<List<JournalEntry>> getAllJournalEntriesByUserId(
            @Parameter(
                    description = "MongoDB User ID",
                    schema = @Schema(
                            type = "string",
                            example = "675a91c2e8b34f1234567890"
                    )
            )
            @PathVariable("id") ObjectId uid) {

        String username = getCurrentUsername();

        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userService.findById(uid);

        if (user == null ||
                !user.getUsername().equals(username)) {
            return ResponseEntity.notFound().build();
        }

        List<JournalEntry> entries =
                userService.findAllJournalEntriesByUid(uid, username);

        return ResponseEntity.ok(entries);
    }

    // Get a particular journal entry
    @GetMapping("/id/{id}")
    public ResponseEntity<JournalEntry> getJournalEntryById(
            @Parameter(
                    description = "MongoDB Journal entry ID",
                    schema = @Schema(type = "string",
                            example = "675a91c2e8b34f1234567890")
            )
            @PathVariable ObjectId id) {
        String username = getCurrentUsername();
        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        User user = userService.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        JournalEntry entry = journalService.getJournalById(user, id);
        if (entry == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(entry);
    }

    // Create a new journal entry
    // Create a new journal entry
    @PostMapping
    public ResponseEntity<JournalEntry> addNewEntry(
            @Valid @RequestBody JournalEntryRequest request) {
        // Get authenticated username
        String username = getCurrentUsername();
        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Find authenticated user
        User user = userService.findByUsername(username);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        // Convert DTO into JournalEntry entity
        JournalEntry newEntry = new JournalEntry();
        newEntry.setTitle(request.getTitle());
        newEntry.setContent(request.getContent());
        // Save journal entry
        JournalEntry savedEntry =
                journalService.addNewEntry(newEntry, user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedEntry);
    }

    // Update a journal entry
    // Update a journal entry
    @PutMapping("/id/{id}")
    public ResponseEntity<JournalEntry> updateEntryById(
            @Valid @RequestBody JournalEntryRequest request,
            @Parameter(description = "MongoDB Journal entry ID",
                    schema = @Schema(type = "string",
                            example = "675a91c2e8b34f1234567890"))
            @PathVariable ObjectId id) {
        System.out.println("UPDATE CONTROLLER REACHED");
        String username = getCurrentUsername();
        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        User user = userService.findByUsername(username);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        // Convert DTO into JournalEntry entity
        JournalEntry newEntry = new JournalEntry();
        newEntry.setTitle(request.getTitle());
        newEntry.setContent(request.getContent());
        // Update journal entry
        JournalEntry updatedEntry =
                journalService.updateEntryById(newEntry, user, id);

        if (updatedEntry == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedEntry);
    }

    // Delete a journal entry
    @DeleteMapping("/id/{id}")
    public ResponseEntity<JournalEntry> deleteEntryById(
            @Parameter(
                    description = "MongoDB Journal entry ID",
                    schema = @Schema(type = "string",
                            example = "675a91c2e8b34f1234567890")
            )
            @PathVariable ObjectId id
    ) {

        String username = getCurrentUsername();

        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userService.findByUsername(username);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        JournalEntry deletedEntry =
                journalService.deleteEntryById(id, user);

        if (deletedEntry == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(deletedEntry);
    }
}
