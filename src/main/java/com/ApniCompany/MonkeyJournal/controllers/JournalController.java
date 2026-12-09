package com.ApniCompany.MonkeyJournal.controllers;

import com.ApniCompany.MonkeyJournal.models.JournalEntry;
import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.services.JournalService;
import com.ApniCompany.MonkeyJournal.services.UserService;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@Slf4j
@RestController
@RequestMapping("/journal")
public class JournalController {

    private UserService userService;
    private JournalService journalService;
    public JournalController(UserService userService,
                             JournalService journalService){
        this.userService = userService;
        this.journalService=journalService;
    }
    private Authentication authentication(){
        return SecurityContextHolder.getContext().getAuthentication();
    }


    @GetMapping("/id/{id}")
    public ResponseEntity<JournalEntry> getJournalEntryById(
            @PathVariable ObjectId id) {

        String username = authentication().getName();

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

    @PostMapping
    public ResponseEntity<JournalEntry> addNewEntry(@RequestBody JournalEntry newEntry){
        try {
            String username = authentication().getName();
            User user = userService.findByUsername(username);
            if(user==null){
                return ResponseEntity.notFound().build();

            }
            journalService.addNewEntry(newEntry,user);
            return new ResponseEntity<>(newEntry,HttpStatus.CREATED);
        }catch (Exception e){
            System.out.println(e);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }


        @PutMapping("/id/{id}")
        public ResponseEntity<JournalEntry> updateEntryById(@RequestBody JournalEntry newEntry,
                                                            @PathVariable ObjectId id){
        try {
            //getting authenticated user
            String username = authentication().getName();

            //validating user from database
            User user = userService.findByUsername(username);
            if(user==null){
                return ResponseEntity.notFound().build();
            }

            //validating the journal entry belongs to authenticated user or not.
            Optional<JournalEntry> entry = user.getJournalEntries()
                    .stream().filter(e->e.getId()
                            .equals(id)).findFirst();
            if(entry.isEmpty()){
                return ResponseEntity.notFound().build();
            }

            //calling journal service to update data.
            return new ResponseEntity<>(journalService.updateEntryById(newEntry, user, id),HttpStatus.OK);
        }catch (Exception e){
            System.out.println(e);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }



    @DeleteMapping("/id/{id}")
    public ResponseEntity<JournalEntry> deleteEntryById(
            @PathVariable ObjectId id) {

        String username = authentication().getName();

        User user = userService.findByUsername(username);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        JournalEntry deletedEntry = journalService.deleteEntryById(id, user);

        if (deletedEntry == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(deletedEntry);
    }


}
