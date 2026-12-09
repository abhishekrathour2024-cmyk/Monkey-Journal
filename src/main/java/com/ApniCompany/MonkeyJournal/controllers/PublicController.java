package com.ApniCompany.MonkeyJournal.controllers;

//import com.ApniCompany.MonkeyJournal.Utils.JWTUtils;
import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.services.MyUserDetailsService;
import com.ApniCompany.MonkeyJournal.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/public")
public class PublicController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private MyUserDetailsService userDetailsService;
//    @Autowired
//    private JWTUtils jwt;


    private final UserService userService;
    public PublicController(UserService userService) {
        this.userService = userService;


    }

    //registering and User
    @PostMapping("/signup")
    public ResponseEntity<User> addNewUser(@RequestBody User user){
        try{
            return new ResponseEntity<>(userService.addNewUser(user), HttpStatus.CREATED);
        }catch (Exception e){
            System.out.println(e);
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody User user){
        try{
            return new ResponseEntity<>(userService.verify(user), HttpStatus.OK);
        }catch (Exception e){
            e.printStackTrace();
           throw new UsernameNotFoundException("User Not Found");
        }


    }



}
