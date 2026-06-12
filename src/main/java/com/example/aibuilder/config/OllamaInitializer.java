package com.example.aibuilder.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class OllamaInitializer implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {

        try {
            ProcessBuilder pb = new ProcessBuilder("cmd", "/c", "ollama serve");
            pb.start();

            System.out.println("Ollama started automatically");

        } catch (Exception e) {
            System.out.println("Ollama already running or failed to start");
        }
    }
}