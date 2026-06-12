package com.example.aibuilder.service;

import com.example.aibuilder.entity.ChatMessage;
import com.example.aibuilder.entity.ChatSession;
import com.example.aibuilder.repository.ChatMessageRepository;
import com.example.aibuilder.repository.ChatSessionRepository;
import com.example.aibuilder.repository.UserRepository;
import com.example.aibuilder.llm.OllamaService;
import com.example.aibuilder.engine.PromptRefiner;
import com.example.aibuilder.engine.ComplexityHandler;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final ChatSessionRepository sessionRepo;
    private final ChatMessageRepository messageRepo;
    private final UserRepository userRepo;

    private final OllamaService ollamaService;
    private final PromptRefiner refiner;
    private final ComplexityHandler complexityHandler;

    public ChatService(ChatSessionRepository sessionRepo,
                       ChatMessageRepository messageRepo,
                       UserRepository userRepo,
                       OllamaService ollamaService,
                       PromptRefiner refiner,
                       ComplexityHandler complexityHandler) {

        this.sessionRepo = sessionRepo;
        this.messageRepo = messageRepo;
        this.userRepo = userRepo;
        this.ollamaService = ollamaService;
        this.refiner = refiner;
        this.complexityHandler = complexityHandler;
    }

    // 🚀 MAIN METHOD
    public ChatMessage processMessage(String email,
                                      Long sessionId,
                                      String userInput,
                                      String complexity) {

        if (userInput == null || userInput.isBlank()) {
            throw new RuntimeException("User input cannot be empty");
        }

        ChatSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        // 1. SAVE USER MESSAGE
        ChatMessage userMsg = new ChatMessage();
        userMsg.setSession(session);
        userMsg.setRole("USER");
        userMsg.setContent(userInput);
        messageRepo.save(userMsg);

        // 2. FETCH CONTEXT
        List<ChatMessage> recentMessages =
                messageRepo.findTop20BySessionIdOrderByTimestampDesc(sessionId);

        String context = buildConversationContext(recentMessages);

        // 3. PROMPT BUILDING
        String refinedPrompt = refiner.buildChatPrompt(userInput);

        String finalPrompt = """
%s

Conversation Context:
%s

Respond clearly to the latest user query.
""".formatted(refinedPrompt, context);

        // 4. COMPLEXITY
        finalPrompt = complexityHandler.enhancePrompt(finalPrompt, complexity);

        // 5. MODEL
        String model = resolveModel(complexity);

        // 6. LLM CALL
        String aiOutput;
        try {
            aiOutput = ollamaService.generate(model, finalPrompt);
        } catch (Exception e) {
            aiOutput = "AI service temporarily unavailable.";
        }

        // 7. SAVE AI RESPONSE
        ChatMessage aiMsg = new ChatMessage();
        aiMsg.setSession(session);
        aiMsg.setRole("AI");
        aiMsg.setContent(aiOutput);

        return messageRepo.save(aiMsg);
    }

    // 🧠 CONTEXT BUILDER
    private String buildConversationContext(List<ChatMessage> messages) {

        StringBuilder context = new StringBuilder();

        for (int i = messages.size() - 1; i >= 0; i--) {
            ChatMessage msg = messages.get(i);

            if ("USER".equalsIgnoreCase(msg.getRole())) {
                context.append("User: ").append(msg.getContent()).append("\n");
            } else {
                context.append("AI: ").append(msg.getContent()).append("\n");
            }
        }

        return context.toString();
    }

    // 🧠 MODEL ROUTING
    private String resolveModel(String complexity) {

        if(complexity == null){
            return "gemma4:latest";
        }

        switch (complexity.toLowerCase()) {

            case "simple":
                return "gemma4:latest";

            case "medium":
                return "gemma4:latest";

            case "complex":
                return "gemma4:latest";

            default:
                return "gemma4:latest";
        }
    }
}