
package com.ApniCompany.MonkeyJournal.services;

import com.ApniCompany.MonkeyJournal.models.JournalEntry;
import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.repositories.JournalRepository;
import com.ApniCompany.MonkeyJournal.repositories.UserRepository;

import org.bson.types.ObjectId;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JournalRepository journalRepository;

    public UserService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            JournalRepository journalRepository) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.journalRepository = journalRepository;
    }

    // Register a new user
    public User addNewUser(User user) {

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Never accept roles supplied by the client during signup
        user.setRoles(List.of("USER"));

        return userRepository.save(user);
    }

    // Save user
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    // Find user by username
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Find user by ID
    public User getUserById(ObjectId id) {
        return userRepository.findById(id).orElse(null);
    }

    // Get user by username
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Update user by username
    public User updateUserByUsername(User user, User userInDb) {

        if (user == null || userInDb == null) {
            return null;
        }

        // Update username only when a non-empty value is supplied
        if (user.getUsername() != null &&
                !user.getUsername().isBlank()) {
            userInDb.setUsername(user.getUsername());
        }

        // Update password only when a new password is supplied
        if (user.getPassword() != null &&
                !user.getPassword().isBlank()) {

            boolean samePassword = passwordEncoder.matches(
                    user.getPassword(),
                    userInDb.getPassword()
            );

            if (!samePassword) {
                userInDb.setPassword(
                        passwordEncoder.encode(user.getPassword())
                );
            }
        }

        // Do not update roles or journal entries from client input
        return userRepository.save(userInDb);
    }

    // Delete user by username
    public User deleteUserByUsername(User user, String username) {

        if (user == null || username == null ||
                !username.equals(user.getUsername())) {
            return null;
        }

        userRepository.delete(user);
        return user;
    }

    // Find user by ID
    public User getUserByUserId(ObjectId id) {
        return userRepository.findUserById(id);
    }

    // Verify login credentials and generate JWT
    public String verify(User user) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                user.getUsername(),
                                user.getPassword()
                        )
                );

        if (!authentication.isAuthenticated()) {
            throw new BadCredentialsException("Authentication failed");
        }

        return jwtService.generateToken(authentication.getName());
    }

    // Find user by ID
    public User findById(ObjectId uid) {
        return userRepository.findUserById(uid);
    }

    // Get journal entries belonging to a particular user
    public List<JournalEntry> findAllJournalEntriesByUid(
            ObjectId uid, String username) {

        User user = userRepository.findById(uid).orElse(null);

        if (user == null ||
                !user.getUsername().equals(username)) {
            return List.of();
        }

        return user.getJournalEntries() == null
                ? List.of()
                : user.getJournalEntries();
    }
}
