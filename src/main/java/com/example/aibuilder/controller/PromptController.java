package com.example.aibuilder.controller;

import com.example.aibuilder.model.PromptRequest;
import com.example.aibuilder.model.PromptResponse;
import com.example.aibuilder.service.PromptService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PromptController {

    private final PromptService promptService;

    public PromptController(PromptService promptService) {
        this.promptService = promptService;
    }

    @PostMapping("/generate")
    public PromptResponse generate(@RequestBody PromptRequest request) {
        return promptService.processPrompt(request);
    }
}