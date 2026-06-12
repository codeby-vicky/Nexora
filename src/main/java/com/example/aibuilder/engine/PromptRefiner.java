package com.example.aibuilder.engine;

import com.example.aibuilder.model.PromptRequest;
import org.springframework.stereotype.Component;

@Component
public class PromptRefiner {

    // 🔹 CHAT MODE (used in ChatService)
    public String buildChatPrompt(String userInput) {

        return """
You are an expert AI assistant.

Guidelines:
- Provide clear, structured answers
- Be accurate and professional
- Avoid unnecessary verbosity

User Query:
%s
""".formatted(userInput);
    }

    // 🔹 PROJECT GENERATION MODE (used in PromptService)
    public String buildPrompt(PromptRequest request) {

        return """
        You are an elite software architect and senior engineer.
        
        Goal:
        Generate a complete production-ready project.
        
        Project Type:
        %s
        
        User Requirement:
        %s
        
        Tech Stack:
        %s
        
        Complexity:
        %s
        
        Instructions:
        
        1. Analyze the user's idea.
        2. Fill reasonable missing details.
        3. Design scalable architecture.
        4. Create folder structure.
        5. Create all required files.
        6. Include backend, frontend, database and configuration files when required.
        7. Ensure code compiles without errors.
        8. Follow best practices.
        9. Return ONLY valid JSON.
        
        JSON Format:
        
        {
          "projectName":"...",
          "files":[
            {
              "path":"src/main/...",
              "content":"..."
            }
          ]
        }
""".formatted(
                request.getProjectType(),
                request.getUserPrompt(),
                request.getTechStack(),
                request.getComplexity()
        );
    }
}