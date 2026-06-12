package com.example.aibuilder.repository;

import com.example.aibuilder.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // ✅ REQUIRED METHOD
    Optional<User> findByEmailIgnoreCase(String email);

    // (Optional but useful)
    Optional<User> findByEmail(String email);
}