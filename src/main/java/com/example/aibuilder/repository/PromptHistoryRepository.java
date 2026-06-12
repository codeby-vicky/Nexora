package com.example.aibuilder.repository;

import com.example.aibuilder.entity.PromptHistory;
import com.example.aibuilder.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PromptHistoryRepository extends JpaRepository<PromptHistory, Long> {
    List<PromptHistory> findByUser(User user);
}