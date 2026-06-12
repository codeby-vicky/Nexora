package com.example.aibuilder.controller;

import com.example.aibuilder.dto.*;
import com.example.aibuilder.entity.User;
import com.example.aibuilder.repository.UserRepository;
import com.example.aibuilder.config.JwtUtil;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepo,
                          PasswordEncoder encoder,
                          JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/signup")
    public String signup(@RequestBody LoginRequest req) {

        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));

        userRepo.save(user);

        return "User registered";
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest req) {

        System.out.println("===== LOGIN REQUEST =====");
        System.out.println("Email: " + req.getEmail());

        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> {
                    System.out.println("USER NOT FOUND");
                    return new RuntimeException("User not found");
                });

        System.out.println("USER FOUND");

        boolean valid = encoder.matches(
                req.getPassword(),
                user.getPassword()
        );

        System.out.println("PASSWORD MATCH: " + valid);

        if (!valid) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getEmail());

        System.out.println("TOKEN GENERATED");

        return new AuthResponse(token, user.getEmail());
    }
}