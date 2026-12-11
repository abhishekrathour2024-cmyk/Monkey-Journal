
package com.ApniCompany.MonkeyJournal.services;

import com.ApniCompany.MonkeyJournal.exceptions.JournalEntryNotFoundException;
import com.ApniCompany.MonkeyJournal.models.JournalEntry;
import com.ApniCompany.MonkeyJournal.models.User;
import org.bson.types.ObjectId;
import com.ApniCompany.MonkeyJournal.repositories.JournalRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JournalServiceTest {

    @Mock
    private JournalRepository journalRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private JournalService journalService;

    @Test
    void shouldAddNewJournalEntry() {

        // Arrange
        User user = new User();

        JournalEntry newEntry = new JournalEntry();
        newEntry.setTitle("Test Journal");
        newEntry.setContent("Learning JUnit and Mockito");

        when(journalRepository.save(any(JournalEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        JournalEntry savedEntry =
                journalService.addNewEntry(newEntry, user);

        // Assert
        assertNotNull(savedEntry);
        assertNotNull(savedEntry.getTime());

        assertEquals("Test Journal", savedEntry.getTitle());
        assertEquals("Learning JUnit and Mockito", savedEntry.getContent());

        assertTrue(user.getJournalEntries().contains(savedEntry));

        verify(journalRepository, times(1)).save(newEntry);
        verify(userService, times(1)).saveUser(user);
    }


    @Test
    void shouldThrowExceptionWhenJournalEntryIsNull() {

        User user = new User();

        assertThrows(
                IllegalArgumentException.class,
                () -> journalService.addNewEntry(null, user)
        );

        verifyNoInteractions(journalRepository, userService);
    }

    @Test
    void shouldThrowExceptionWhenUserIsNull() {

        JournalEntry entry = new JournalEntry();
        entry.setTitle("Test");
        entry.setContent("Test content");

        assertThrows(
                IllegalArgumentException.class,
                () -> journalService.addNewEntry(entry, null)
        );

        verifyNoInteractions(journalRepository, userService);
    }



    @Test
    void shouldReturnJournalEntryWhenUserOwnsIt() {
        User user = new User();

        JournalEntry entry = new JournalEntry();
        ObjectId entryId = new ObjectId();

        entry.setId(entryId);
        entry.setTitle("My Journal");
        entry.setContent("Testing retrieval");

        user.getJournalEntries().add(entry);

        JournalEntry result =
                journalService.getJournalById(user, entryId);

        assertNotNull(result);
        assertEquals("My Journal", result.getTitle());
        assertEquals("Testing retrieval", result.getContent());
    }


    @Test
    void shouldUpdateJournalEntryWhenUserOwnsIt() {
        User user = new User();

        JournalEntry existingEntry = new JournalEntry();
        ObjectId entryId = new ObjectId();

        existingEntry.setId(entryId);
        existingEntry.setTitle("Old Title");
        existingEntry.setContent("Old Content");

        user.getJournalEntries().add(existingEntry);

        JournalEntry updatedEntry = new JournalEntry();
        updatedEntry.setTitle("New Title");
        updatedEntry.setContent("New Content");

        when(journalRepository.save(any(JournalEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        JournalEntry result =
                journalService.updateEntryById(updatedEntry, user, entryId);

        assertEquals("New Title", result.getTitle());
        assertEquals("New Content", result.getContent());

        verify(journalRepository, times(1)).save(existingEntry);
    }


    @Test
    void shouldThrowExceptionWhenUpdatingEntryNotOwnedByUser() {
        User user = new User();

        JournalEntry updatedEntry = new JournalEntry();
        updatedEntry.setTitle("Hacked Title");
        updatedEntry.setContent("Hacked Content");

        ObjectId anotherUsersEntryId = new ObjectId();

        assertThrows(JournalEntryNotFoundException.class,
                () -> journalService.updateEntryById(
                        updatedEntry, user, anotherUsersEntryId));

        verifyNoInteractions(journalRepository);
    }

    @Test
    void shouldDeleteJournalEntryWhenUserOwnsIt() {
        User user = new User();

        JournalEntry entry = new JournalEntry();
        ObjectId entryId = new ObjectId();

        entry.setId(entryId);
        entry.setTitle("Delete Me");
        entry.setContent("Testing deletion");

        user.getJournalEntries().add(entry);

        JournalEntry deletedEntry =
                journalService.deleteEntryById(entryId, user);

        assertNotNull(deletedEntry);
        assertEquals(entryId, deletedEntry.getId());

        assertFalse(user.getJournalEntries().contains(entry));

        verify(journalRepository, times(1)).deleteById(entryId);
        verify(userService, times(1)).saveUser(user);
    }

    @Test
    void shouldThrowExceptionWhenDeletingEntryNotOwnedByUser() {
        User user = new User();
        ObjectId anotherUsersEntryId = new ObjectId();

        assertThrows(JournalEntryNotFoundException.class,
                () -> journalService.deleteEntryById(
                        anotherUsersEntryId, user));

        verifyNoInteractions(journalRepository, userService);
    }

    @Test
    void shouldReturnAllEntriesForUsername() {
        User user = new User();

        JournalEntry first = new JournalEntry();
        first.setId(new ObjectId());
        first.setTitle("First");
        first.setContent("First entry");

        JournalEntry second = new JournalEntry();
        second.setId(new ObjectId());
        second.setTitle("Second");
        second.setContent("Second entry");

        user.getJournalEntries().add(first);
        user.getJournalEntries().add(second);

        when(userService.findByUsername("Monkey_123"))
                .thenReturn(user);

        List<JournalEntry> result =
                journalService.getAllEntryByUsername("Monkey_123");

        assertEquals(2, result.size());
        assertEquals("First", result.get(0).getTitle());
        assertEquals("Second", result.get(1).getTitle());

        verify(userService, times(1))
                .findByUsername("Monkey_123");
    }

    @Test
    void shouldReturnEmptyListWhenUserDoesNotExist() {
        when(userService.findByUsername("unknown_user"))
                .thenReturn(null);

        List<JournalEntry> result =
                journalService.getAllEntryByUsername("unknown_user");

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(userService, times(1))
                .findByUsername("unknown_user");
    }


}
