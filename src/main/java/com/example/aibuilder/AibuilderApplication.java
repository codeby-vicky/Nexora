package com.example.aibuilder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AibuilderApplication {

	public static void main(String[] args) {

		System.out.println("================================");
		System.out.println("AI BUILDER STARTING");
		System.out.println("================================");

		SpringApplication.run(AibuilderApplication.class, args);
	}
}