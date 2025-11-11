package com.tp7.flutter.restControllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.tp7.flutter.entities.User;
import com.tp7.flutter.repos.UserRepository;
import com.tp7.flutter.security.JwtUtil;

@RestController
@CrossOrigin("*")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);
        return userRepository.save(user);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody User user) {
        System.out.println("Received login request for email: " + user.getEmail());
        User existingUser = userRepository.findByEmail(user.getEmail());
        Map<String, Object> response = new HashMap<>();

        if (existingUser != null) {
            System.out.println("User found: " + existingUser.getEmail());
            System.out.println("Password matches: " + passwordEncoder.matches(user.getPassword(), existingUser.getPassword()));
        }

        if (existingUser != null && passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
            String token = jwtUtil.generateToken(existingUser.getEmail());
            System.out.println("Generated token: " + token);
            response.put("token", token);
            response.put("id", existingUser.getId());
            response.put("email", existingUser.getEmail());
            return response;
        } else {
            System.out.println("Invalid credentials for " + user.getEmail());
            response.put("error", "Invalid credentials");
            return response;
        }
    }

}