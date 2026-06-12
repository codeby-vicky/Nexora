package com.example.aibuilder.repository;

import com.example.aibuilder.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // 🔥 Get latest messages (LIMIT)
    List<ChatMessage> findTop20BySessionIdOrderByTimestampDesc(Long sessionId);

    // Full history (optional)
    List<ChatMessage> findBySessionIdOrderByTimestampAsc(Long sessionId);
}