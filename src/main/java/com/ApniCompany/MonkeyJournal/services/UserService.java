package com.ApniCompany.MonkeyJournal.services;

import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.repositories.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtService jwtService;

    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();


    private UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;


    }

    public User addNewUser(User user) {
        user.setPassword((passwordEncoder.encode(user.getPassword())));
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            user.setRoles(List.of("USER"));
        }

        return userRepository.save(user);
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

@Transactional
    public User getUserById(ObjectId id) {
        User user = userRepository.findById(id).orElse(null);
        userRepository.deleteById(id);
        return user;
        }

        //get user by username
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

        //updating user by username
    public User updateUserByUsername(User user, User userInDb) {
        userInDb.setUsername(user.getUsername());
        if(user.getPassword()!=userInDb.getPassword()){
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        userInDb.setPassword(user.getPassword());
         return userRepository.save(userInDb);
    }

    public User deleteUserByUsername(User user, String username){
        userRepository.deleteById(user.getId());
            return user;
        }

        public User getUserByUserId(ObjectId id){
         return userRepository.findUserById(id);

        }


    public String verify(User user) {
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));
        if(authentication.isAuthenticated()){
            return jwtService.generateToken(user.getUsername());
        }
        return "Failed";
    }
}

