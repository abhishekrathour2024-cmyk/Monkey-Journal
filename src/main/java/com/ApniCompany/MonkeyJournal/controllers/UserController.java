package com.ApniCompany.MonkeyJournal.controllers;

import com.ApniCompany.MonkeyJournal.models.JournalEntry;
import com.ApniCompany.MonkeyJournal.models.User;
import com.ApniCompany.MonkeyJournal.services.UserService;
import org.bson.types.ObjectId;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    private UserService userService;

    //Constructor injection
    public UserController(UserService userService){
        this.userService = userService;
    }

   private Authentication authentication(){
       return SecurityContextHolder.getContext().getAuthentication();
    }


    //Get user by username
    @GetMapping
    public ResponseEntity<User> getUserByUsername()throws UsernameNotFoundException {
        try{
            String username = authentication().getName();
            User user = userService.findByUsername(username);
            if(user==null){
               throw new UsernameNotFoundException("User Not found "+ username);
            }
            return new ResponseEntity<>(userService.getUserByUsername(username),HttpStatus.OK);
        } catch (Exception e) {
            System.out.println(e);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping("id/{id}")
    public ResponseEntity<User> getUserByUserId(@PathVariable ObjectId id){
        User user = userService.getUserByUserId(id);
        String username = authentication().getName();
        if(user.getUsername().equals(username)){
            return new ResponseEntity<>(user,HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }


    @PutMapping
    public ResponseEntity<User> updateUserByUsername(@RequestBody User user){
        try{
            String username = authentication().getName();
            User userInDb = userService.findByUsername(username);
            if(userInDb==null){
               return null;
            }
            return new ResponseEntity<>(userService.updateUserByUsername(user, userInDb),HttpStatus.OK);
        }
        catch (NullPointerException e){
            System.out.println(e);
        }catch (Exception e) {
            System.out.println(e);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping
    public ResponseEntity<User> deleteUserByUsername(){
        try{
            String username = authentication().getName();
            User user = userService.findByUsername(username);
            if(user==null){
                return null;
            }
            return new ResponseEntity<>(userService.deleteUserByUsername(user, username),HttpStatus.OK);
        } catch (Exception e) {
            System.out.println(e);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

}
