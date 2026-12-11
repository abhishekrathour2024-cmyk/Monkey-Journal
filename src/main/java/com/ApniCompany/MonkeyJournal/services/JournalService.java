
package com.ApniCompany.MonkeyJournal.services;

import com.ApniCompany.MonkeyJournal.models.JournalEntry;
import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.exceptions.JournalEntryNotFoundException;
import com.ApniCompany.MonkeyJournal.repositories.JournalRepository;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class JournalService {

    private final JournalRepository journalRepository;
    private final UserService userService;

    // Constructor injection
    public JournalService(
            JournalRepository journalRepository,
            UserService userService) {

        this.journalRepository = journalRepository;
        this.userService = userService;
    }

    // Get journal entry by ID, only if it belongs to the user
    public JournalEntry getJournalById(User user, ObjectId id) {

        if (user == null || id == null ||
                user.getJournalEntries() == null) {
            throw new JournalEntryNotFoundException();
        }

        return user.getJournalEntries()
                .stream()
                .filter(entry -> id.equals(entry.getId()))
                .findFirst()
                .orElseThrow(JournalEntryNotFoundException::new);
    }

    // Add new journal entry
    @Transactional
    public JournalEntry addNewEntry(JournalEntry newEntry, User user) {

        if (newEntry == null || user == null) {
            throw new IllegalArgumentException(
                    "Journal entry and user cannot be null"
            );
        }

        JournalEntry entry = new JournalEntry();

        // Copy only fields the user is allowed to provide
        entry.setTitle(newEntry.getTitle());
        entry.setContent(newEntry.getContent());

        entry.setTime(LocalDateTime.now());

        JournalEntry savedEntry = journalRepository.save(entry);

        if (user.getJournalEntries() == null) {
            user.setJournalEntries(new ArrayList<>());
        }

        user.getJournalEntries().add(savedEntry);
        userService.saveUser(user);

        return savedEntry;
    }

    // Update journal entry by ID
    public JournalEntry updateEntryById(
            JournalEntry newEntry,
            User user,
            ObjectId id) {

        if (newEntry == null) {
            throw new IllegalArgumentException(
                    "Journal entry cannot be null"
            );
        }

        JournalEntry entryInDb = getJournalById(user, id);

        if (newEntry.getTitle() != null) {
            entryInDb.setTitle(newEntry.getTitle().trim());
        }

        if (newEntry.getContent() != null) {
            entryInDb.setContent(newEntry.getContent());
        }

        return journalRepository.save(entryInDb);
    }


    // Delete journal entry by ID
    @Transactional
    public JournalEntry deleteEntryById(ObjectId id, User user) {
        JournalEntry entry = getJournalById(user, id);
        journalRepository.deleteById(id);
        user.getJournalEntries()
                .removeIf(existingEntry ->
                        id.equals(existingEntry.getId()));
        userService.saveUser(user);
        return entry;
    }

    // Get all journal entries belonging to a username
    public List<JournalEntry> getAllEntryByUsername(String username) {

        User user = userService.findByUsername(username);

        if (user == null || user.getJournalEntries() == null) {
            return List.of();
        }

        return user.getJournalEntries();
    }
}
