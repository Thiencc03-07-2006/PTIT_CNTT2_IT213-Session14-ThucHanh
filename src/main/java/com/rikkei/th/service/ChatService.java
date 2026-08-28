package com.rikkei.th.service;

import com.rikkei.th.dto.ChatResponse;
import com.rikkei.th.dto.SourceResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service responsible for handling AI chat interactions.
 *
 * <p>Orchestration flow:
 * <pre>
 * User Message
 *   ↓
 * ChatClient (with system prompt)
 *   ↓
 * QuestionAnswerAdvisor (RAG via PGVector)
 *   ↓
 * Tool Calling if needed (HrTools)
 *   ↓
 * Final Answer
 * </pre>
 *
 * <p>Spring AI handles the tool calling loop automatically — no manual iteration needed.
 */
@Slf4j
@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * Processes a user message and returns an AI-generated response with source references.
     *
     * @param message the user's question or request
     * @return {@link ChatResponse} containing the answer and retrieved document sources
     */
    public ChatResponse chat(String message) {
        log.info("[ChatService] Received message: '{}'", message);

        try {
            org.springframework.ai.chat.model.ChatResponse aiResponse = chatClient
                    .prompt()
                    .user(message)
                    .call()
                    .chatResponse();

            String answer = aiResponse.getResult().getOutput().getText();
            log.info("[ChatService] AI answer generated, length={}", answer.length());

            List<SourceResponse> sources = extractSources(aiResponse);
            log.info("[ChatService] Extracted {} source(s)", sources.size());

            return ChatResponse.builder()
                    .answer(answer)
                    .sources(sources)
                    .build();

        } catch (Exception ex) {
            log.error("[ChatService] Error during chat processing", ex);
            throw new RuntimeException("Failed to process chat message: " + ex.getMessage(), ex);
        }
    }

    /**
     * Extracts source documents from the advisor context of the AI response metadata.
     *
     * <p>Spring AI's {@link QuestionAnswerAdvisor} stores retrieved documents
     * in the response metadata under {@link QuestionAnswerAdvisor#RETRIEVED_DOCUMENTS}.
     *
     * @param aiResponse the raw chat response from Spring AI
     * @return list of {@link SourceResponse} with document content and score
     */
    private List<SourceResponse> extractSources(org.springframework.ai.chat.model.ChatResponse aiResponse) {
        List<SourceResponse> sources = new ArrayList<>();

        try {
            if (aiResponse.getMetadata() == null) return sources;

            // QuestionAnswerAdvisor stores retrieved docs in metadata using the RETRIEVED_DOCUMENTS key
            Object docsObj = aiResponse.getMetadata().get(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS);
            if (!(docsObj instanceof List<?> docList)) return sources;

            for (Object obj : docList) {
                if (obj instanceof Document doc) {
                    String sourceFile = "unknown";
                    if (doc.getMetadata() != null && doc.getMetadata().containsKey("source")) {
                        Object src = doc.getMetadata().get("source");
                        if (src instanceof String s) sourceFile = s;
                    }

                    Double score = doc.getScore() != null ? doc.getScore() : 0.0;

                    sources.add(SourceResponse.builder()
                            .document(truncate(doc.getText(), 300))
                            .score(score)
                            .source(sourceFile)
                            .build());
                }
            }
        } catch (Exception ex) {
            log.warn("[ChatService] Could not extract sources from response metadata: {}", ex.getMessage());
        }

        return sources;
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    }
}
