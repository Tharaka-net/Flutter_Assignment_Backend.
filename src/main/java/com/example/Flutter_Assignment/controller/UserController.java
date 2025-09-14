package com.example.Flutter_Assignment.controller;


import com.example.Flutter_Assignment.model.User;
import com.example.Flutter_Assignment.repository.UserRepository;
import com.example.Flutter_Assignment.security.JwtUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/signup")
    public Map<String, Object> signup(@RequestParam String name, @RequestParam String email, @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();

        if (userRepository.existsByEmail(email)) {
            response.put("status", "error");
            response.put("message", "Email already exists!");
        } else {
            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPassword(password); // for production, encrypt password

            userRepository.save(user);
            response.put("status", "success");
            response.put("message", "Signup successful!");
        }

        return response;
    }
    
    
    
    // Login API
    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String email, @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();

        // Find user by email and password
        User user = userRepository.findAll()
                .stream()
                .filter(u -> u.getEmail().equals(email) && u.getPassword().equals(password))
                .findFirst()
                .orElse(null);

        if (user != null) {
            // Generate token
            String token = JwtUtils.generateToken(email);

            // Add details to response
            response.put("status", "success");
            response.put("message", "Login successful!");
            response.put("name", user.getName());
            response.put("email", user.getEmail());
            response.put("token", token);  // ✅ Now token is used
        } else {
            response.put("status", "error");
            response.put("message", "Invalid email or password!");
        }

        return response;
    }

    
    
}
