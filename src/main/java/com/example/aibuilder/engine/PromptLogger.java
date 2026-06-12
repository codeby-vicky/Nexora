package com.example.aibuilder.engine;

import org.springframework.stereotype.Component;

import java.io.FileWriter;

@Component
public class PromptLogger {

    public void save(String prompt) {
        try {
            FileWriter writer = new FileWriter("refined-prompt.txt");
            writer.write(prompt);
            writer.close();
        } catch (Exception e) {
            System.out.println("Failed to save prompt");
        }
    }
}