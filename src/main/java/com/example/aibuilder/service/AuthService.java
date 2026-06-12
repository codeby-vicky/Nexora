package com.example.aibuilder.service;

import com.example.aibuilder.entity.User;
import com.example.aibuilder.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 🔐 SIGNUP
    public String signup(String email, String password) {

        if (email == null || email.isBlank() ||
                password == null || password.isBlank()) {
            return "Invalid input";
        }

        String normalizedEmail = email.trim().toLowerCase();

        // ✅ FIXED (Optional handling)
        if (userRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            return "User already exists";
        }

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(password));

        userRepository.save(user);

        return "Signup successful";
    }

    // 🔐 LOGIN
    public User login(String email, String password) {

        if (email == null || password == null) return null;

        Optional<User> userOpt =
                userRepository.findByEmailIgnoreCase(email.trim());

        if (userOpt.isEmpty()) return null;

        User user = userOpt.get();

        if (passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }

        return null;
    }
}