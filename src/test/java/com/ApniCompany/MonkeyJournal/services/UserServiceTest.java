
package com.ApniCompany.MonkeyJournal.services;

import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.models.JournalEntry;
import com.ApniCompany.MonkeyJournal.repositories.UserRepository;
import com.ApniCompany.MonkeyJournal.repositories.JournalRepository;
import com.ApniCompany.MonkeyJournal.services.JwtService;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JournalRepository journalRepository;

    @InjectMocks
    private UserService userService;


    // 1. Signup should encode password and assign USER role
    @Test
    void addNewUserShouldEncodePasswordAndAssignUserRole() {

        User user = new User();
        user.setUsername("testuser");
        user.setPassword("Password@123");
        user.setRoles(List.of("ADMIN"));

        when(passwordEncoder.encode("Password@123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = userService.addNewUser(user);

        assertEquals("encodedPassword", savedUser.getPassword());
        assertEquals(List.of("USER"), savedUser.getRoles());

        verify(passwordEncoder).encode("Password@123");
        verify(userRepository).save(user);
    }


    // 2. Update username and password
    @Test
    void updateUserShouldUpdateUsernameAndEncodeNewPassword() {

        User request = new User();
        request.setUsername("newusername");
        request.setPassword("NewPassword@123");

        User existingUser = new User();
        existingUser.setUsername("oldusername");
        existingUser.setPassword("oldEncodedPassword");
        existingUser.setRoles(List.of("USER"));

        when(passwordEncoder.matches(
                "NewPassword@123", "oldEncodedPassword"))
                .thenReturn(false);

        when(passwordEncoder.encode("NewPassword@123"))
                .thenReturn("newEncodedPassword");

        when(userRepository.save(existingUser))
                .thenReturn(existingUser);

        User updatedUser =
                userService.updateUserByUsername(request, existingUser);

        assertEquals("newusername", updatedUser.getUsername());
        assertEquals("newEncodedPassword", updatedUser.getPassword());
        assertEquals(List.of("USER"), updatedUser.getRoles());

        verify(userRepository).save(existingUser);
    }


    // 3. A user cannot delete another user's account
    @Test
    void deleteUserShouldRejectDifferentUsername() {

        User authenticatedUser = new User();
        authenticatedUser.setUsername("user1");

        User result =
                userService.deleteUserByUsername(authenticatedUser, "user2");

        assertNull(result);

        verify(userRepository, never()).delete(any(User.class));
    }


    // 4. Successful authentication should generate JWT
    @Test
    void verifyShouldReturnJwtAfterSuccessfulAuthentication() {

        User user = new User();
        user.setUsername("testuser");
        user.setPassword("Password@123");

        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        when(authentication.isAuthenticated()).thenReturn(true);

        when(jwtService.generateToken("testuser"))
                .thenReturn("generated.jwt.token");

        String token = userService.verify(user);

        assertEquals("generated.jwt.token", token);

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class));

        verify(jwtService).generateToken("testuser");
    }


    // 5. User should retrieve their own journal entries
    @Test
    void findAllJournalEntriesShouldReturnEntriesForMatchingUsername() {

        ObjectId userId = new ObjectId();

        JournalEntry entry = new JournalEntry();
        entry.setId(new ObjectId());
        entry.setTitle("My Journal");
        entry.setContent("Test content");

        User user = new User();
        user.setUsername("testuser");
        user.setJournalEntries(new ArrayList<>(List.of(entry)));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        List<JournalEntry> result =
                userService.findAllJournalEntriesByUid(userId, "testuser");

        assertEquals(1, result.size());
        assertEquals("My Journal", result.get(0).getTitle());
    }


    // 6. Different username or missing user should return empty list
    @Test
    void findAllJournalEntriesShouldReturnEmptyForUnauthorizedOrMissingUser() {

        ObjectId userId = new ObjectId();

        User user = new User();
        user.setUsername("user1");
        user.setJournalEntries(new ArrayList<>());

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        List<JournalEntry> unauthorizedResult =
                userService.findAllJournalEntriesByUid(userId, "user2");

        assertTrue(unauthorizedResult.isEmpty());

        when(userRepository.findById(any(ObjectId.class)))
                .thenReturn(Optional.empty());

        List<JournalEntry> missingUserResult =
                userService.findAllJournalEntriesByUid(new ObjectId(), "user1");

        assertTrue(missingUserResult.isEmpty());
    }
}
