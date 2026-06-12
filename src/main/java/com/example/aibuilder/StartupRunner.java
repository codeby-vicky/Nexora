package com.example.aibuilder;

import com.example.aibuilder.service.AuthService;
import com.example.aibuilder.service.PromptService;
import com.example.aibuilder.model.PromptRequest;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements CommandLineRunner {

    private final AuthService authService;
    private final PromptService promptService;

    public StartupRunner(AuthService authService,
                         PromptService promptService) {
        this.authService = authService;
        this.promptService = promptService;
    }

    @Override
    public void run(String... args) throws Exception {

        System.out.println("=== AUTO TEST START ===");

        // 1. Signup
        authService.signup("test@gmail.com", "1234");

        // 2. Login
        var user = authService.login("test@gmail.com", "1234");

        if (user == null) {
            System.out.println("Login failed");
            return;
        }

        // 3. Simulate prompt
        PromptRequest req = new PromptRequest();
        req.setUserPrompt("Build a simple blog");
        req.setTechStack("Flask");
        req.setComplexity("basic");
        req.setModel("llama3");

       // promptService.processPrompt(req);

        System.out.println("=== AUTO TEST COMPLETE ===");
    }
}