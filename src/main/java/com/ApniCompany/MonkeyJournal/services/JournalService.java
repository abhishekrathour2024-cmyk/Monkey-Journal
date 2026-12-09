package com.ApniCompany.MonkeyJournal.services;

import com.ApniCompany.MonkeyJournal.models.JournalEntry;
import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.repositories.JournalRepository;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class JournalService {

    private JournalRepository journalRepository;
    private UserService userService;

//Constructor Injection
    public JournalService(JournalRepository journalRepository,
                          UserService userService){
        this.journalRepository = journalRepository;
        this.userService = userService;
    }

    //Get journal By Id
    public JournalEntry getJournalById(User user, ObjectId id) {

        return user.getJournalEntries()
                .stream()
                .filter(entry -> entry.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

//    Add new Journal Entry
    public JournalEntry addNewEntry(JournalEntry newEntry, User user) {
       newEntry.setTime(LocalDateTime.now());
        JournalEntry saved = journalRepository.save(newEntry);
        user.getJournalEntries().add(saved);
        userService.saveUser(user);
        return saved;

    }


    //Update entry by id
    public JournalEntry updateEntryById(JournalEntry newEntry, User user, ObjectId id) {
        JournalEntry entryInDb = journalRepository.findById(id).get();
        entryInDb.setTitle(!newEntry.getTitle().isEmpty()
                ? newEntry.getTitle() : entryInDb.getTitle());

        entryInDb.setContent(!newEntry.getContent().isEmpty()
                ? newEntry.getContent() : entryInDb.getContent());
        journalRepository.save(entryInDb);
        return entryInDb;

    }

    //delete Entry by Id
    @Transactional
    public JournalEntry deleteEntryById(ObjectId id, User user) {

        Optional<JournalEntry> journalEntry = user.getJournalEntries()
                .stream()
                .filter(e -> e.getId().equals(id))
                .findFirst();

        if (journalEntry.isEmpty()) {
            return null;
        }
        JournalEntry entry = journalEntry.get();

        // Delete journal entry from journal collection
        journalRepository.deleteById(id);

        // Remove journal entry reference from user
        user.getJournalEntries()
                .removeIf(x -> x.getId().equals(id));

        // Save updated user
        userService.saveUser(user);
        return entry;
    }

        public List<JournalEntry> getAllEntryByUsername () {
            return journalRepository.findAll();
        }


    public Optional<JournalEntry> findById(ObjectId id) {
        return journalRepository.findById(id);
    }
}
