package com.example.aibuilder.engine;

import org.springframework.stereotype.Component;

@Component
public class ComplexityHandler {

    public String enhancePrompt(String basePrompt, String complexity) {

        if (complexity == null || complexity.isBlank()) {
            return basePrompt;
        }

        return switch (complexity.toLowerCase()) {

            case "small", "simple" -> basePrompt + """

                Instructions:
                - Keep response minimal and concise
                - Focus only on core functionality
                - Avoid unnecessary complexity
                """;

            case "medium" -> basePrompt + """

                Instructions:
                - Provide structured explanation
                - Include examples where necessary
                - Maintain clean and readable format
                """;

            case "advanced", "complex" -> basePrompt + """

                Instructions:
                - Provide deep technical explanation
                - Include architecture and best practices
                - Cover edge cases and optimizations
                - Use professional-level detail
                """;

            default -> basePrompt;
        };
    }
}