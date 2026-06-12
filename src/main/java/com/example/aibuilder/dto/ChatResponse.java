package com.example.aibuilder.dto;

public class ChatResponse {

    private Long sessionId;
    private String role;
    private String content;

    public ChatResponse(Long sessionId, String role, String content) {
        this.sessionId = sessionId;
        this.role = role;
        this.content = content;
    }

    // getters
}