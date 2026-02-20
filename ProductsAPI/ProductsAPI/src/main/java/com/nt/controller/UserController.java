package com.nt.controller;

import com.nt.security.JwtService;
import com.nt.entity.Role;
import com.nt.entity.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/auth/user")
@CrossOrigin("*")
public class UserController {

    @Autowired
    private JwtService jwtService;
    
    @GetMapping
    public String test() {
    	return "ok";
    }

    @PostMapping("/login-user")
    public ResponseEntity<String> login(@RequestParam String username, @RequestParam String password) {


        if ("admin".equals(username) && "admin123".equals(password)) {
            String token = jwtService.generateAccessToken(username, Role.ADMIN);
            return ResponseEntity.ok(token);
        } 
        else if ("user".equals(username) && "user123".equals(password)) {
            String token = jwtService.generateAccessToken(username, Role.USER);
            return ResponseEntity.ok(token);
        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Invalid credentials");
    }
}
