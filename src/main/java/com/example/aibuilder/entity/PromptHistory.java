package com.example.aibuilder.entity;

import jakarta.persistence.*;

@Entity
public class PromptHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String prompt;
    private String response;

    @ManyToOne
    private User user;

    // getters & setters
    public Long getId() { return id; }

    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}