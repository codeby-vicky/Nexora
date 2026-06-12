package com.example.aibuilder.controller;

import com.example.aibuilder.config.JwtUtil;
import com.example.aibuilder.dto.*;
import com.example.aibuilder.entity.*;
import com.example.aibuilder.repository.*;
import com.example.aibuilder.service.ChatService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;
    private final ChatSessionRepository sessionRepo;
    private final UserRepository userRepo;
    private final JwtUtil jwtUtil;

    public ChatController(ChatService chatService,
                          ChatSessionRepository sessionRepo,
                          UserRepository userRepo,
                          JwtUtil jwtUtil) {

        this.chatService = chatService;
        this.sessionRepo = sessionRepo;
        this.userRepo = userRepo;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/send")
    public ChatResponse send(@RequestBody ChatRequest req,
                             @RequestHeader("Authorization") String token) {

        System.out.println("AUTH HEADER = " + token);
        String email = extractEmail(token);
        System.out.println("EMAIL FROM JWT = " + email);

        // CREATE SESSION IF NULL
        ChatSession session;

        if (req.getSessionId() == null) {
            User user = userRepo.findByEmail(email).orElseThrow();

            session = new ChatSession();
            session.setUser(user);
            session = sessionRepo.save(session);

        } else {
            session = sessionRepo.findById(req.getSessionId()).orElseThrow();
        }

        ChatMessage msg = chatService.processMessage(
                email,
                session.getId(),
                req.getMessage(),
                req.getComplexity()
        );

        return new ChatResponse(
                session.getId(),
                msg.getRole(),
                msg.getContent()
        );
    }

    private String extractEmail(String token) {

        token = token.replace("Bearer ", "");

        return jwtUtil.extractEmail(token);
    }
}