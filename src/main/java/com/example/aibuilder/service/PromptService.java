package com.example.aibuilder.service;

import com.example.aibuilder.engine.*;
import com.example.aibuilder.llm.OllamaService;
import com.example.aibuilder.model.*;
import com.example.aibuilder.entity.*;
import com.example.aibuilder.repository.*;
import com.example.aibuilder.config.JwtFilter;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

@Service
public class PromptService {

    private final PromptRefiner refiner;
    private final OllamaService ollamaService;
    private final FileBuilder fileBuilder;
    private final PromptHistoryRepository historyRepo;
    private final UserRepository userRepo;
    private final ProjectParser parser;
    private final PromptLogger logger;
    private final LLMValidator validator;
    private final ComplexityHandler complexityHandler;
    private final BuildTracker tracker;

    public PromptService(PromptRefiner refiner,
                         OllamaService ollamaService,
                         FileBuilder fileBuilder,
                         PromptHistoryRepository historyRepo,
                         UserRepository userRepo,
                         ProjectParser parser,
                         PromptLogger logger,
                         LLMValidator validator,
                         ComplexityHandler complexityHandler,
                         BuildTracker tracker) {

        this.refiner = refiner;
        this.ollamaService = ollamaService;
        this.fileBuilder = fileBuilder;
        this.historyRepo = historyRepo;
        this.userRepo = userRepo;
        this.parser = parser;
        this.logger = logger;
        this.validator = validator;
        this.complexityHandler = complexityHandler;
        this.tracker = tracker;
    }

    public PromptResponse processPrompt(PromptRequest request) {

        try {

            tracker.update(
                    "Understanding Idea",
                    10
            );

            String refinedPrompt = refiner.buildPrompt(request);

            tracker.update(
                    "Planning Architecture",
                    30
            );

            String enhancedPrompt = complexityHandler.enhancePrompt(
                    refinedPrompt,
                    request.getComplexity()
            );

            if(enhancedPrompt.length() > 1500)
            {
                enhancedPrompt =
                        enhancedPrompt.substring(0,1500);
            }

            logger.save(enhancedPrompt);

            String model = request.getModel();

            if(model == null || model.isBlank()){

                model = "gemma4:latest";
            }

            String llmOutput = null;

            for (int i = 0; i < 3; i++) {

                try {

                    tracker.update(
                            "Generating AI Output",
                            60
                    );

                    llmOutput =
                            ollamaService.generate(
                                    model,
                                    enhancedPrompt
                            );

                } catch (Exception ex) {

                    System.out.println(
                            "Primary model failed. Switching to Gemma."
                    );

                    llmOutput =
                            ollamaService.generate(
                                    "gemma4:latest",
                                    enhancedPrompt
                            );
                }

                if (validator.isValid(llmOutput)) {
                    break;
                }

                System.out.println("Retrying LLM... Attempt: " + (i + 1));
            }

            if (!validator.isValid(llmOutput)) {
                throw new RuntimeException("LLM failed to generate valid JSON");
            }

            JsonNode projectJson = parser.parse(llmOutput);

            tracker.update(
                    "Building Project Files",
                    90
            );

            fileBuilder.buildProject(projectJson);

            // ✅ FIXED USER FETCH
            String email = JwtFilter.currentUser.get();
            User user = null;

            if (email != null) {
                user = userRepo
                        .findByEmailIgnoreCase(email)
                        .orElse(null);
            }

            PromptHistory history = new PromptHistory();
            history.setPrompt(request.getUserPrompt());
            history.setResponse(llmOutput);
            history.setUser(user);

            historyRepo.save(history);

            tracker.update(
                    "Completed",
                    100
            );

            return new PromptResponse("SUCCESS", "Project generated successfully");

        } catch (Exception e) {
            e.printStackTrace();
            return new PromptResponse("ERROR", e.getMessage());
        }
    }
}