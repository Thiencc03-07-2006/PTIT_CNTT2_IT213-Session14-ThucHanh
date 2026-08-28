package com.rikkei.th;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Rikkei Internal AI Assistant - Main Application Entry Point.
 * <p>
 * Provides RAG-based Q&A using Spring AI 2.0, PGVector, and OpenRouter.
 */
@SpringBootApplication
public class AssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(AssistantApplication.class, args);
    }
}
