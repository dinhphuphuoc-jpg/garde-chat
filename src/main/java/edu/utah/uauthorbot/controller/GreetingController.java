package edu.utah.uauthorbot.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GreetingController {

    @GetMapping("/greet/user")
    public ResponseEntity<String> greetingUser() {
        return new ResponseEntity<>("Welcome, you have USER role", HttpStatus.OK);
    }

    @GetMapping("/greet/admin")
    public ResponseEntity<String> greetingAdmin() {
        return new ResponseEntity<>("Welcome, you have ADMIN role", HttpStatus.OK);
    }

    @GetMapping("/greet/userOrAdmin")
    public ResponseEntity<String> greetingUserOrAdmin() {
        return new ResponseEntity<>("Welcome, you have USER and ADMIN role", HttpStatus.OK);
    }

}