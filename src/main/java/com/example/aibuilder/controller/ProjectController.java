package com.example.aibuilder.controller;

import com.example.aibuilder.dto.ProjectResponse;
import com.example.aibuilder.model.PromptRequest;
import com.example.aibuilder.llm.OllamaService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/prompt")
public class ProjectController {

    private final OllamaService ollamaService;
    private final ObjectMapper mapper;

    public ProjectController(OllamaService ollamaService,
                             ObjectMapper mapper) {
        this.ollamaService = ollamaService;
        this.mapper = mapper;
    }

    @PostMapping("/generate")
    public ProjectResponse generate(@RequestBody PromptRequest request) {

        try {
            String raw = ollamaService.generate("mistral", request.getUserPrompt());

            return mapper.readValue(raw, ProjectResponse.class);

        } catch (Exception e) {
            throw new RuntimeException("AI processing failed: " + e.getMessage());
        }
    }
}