package com.rikkei.th.controller;

import com.rikkei.th.dto.ChatRequest;
import com.rikkei.th.dto.ChatResponse;
import com.rikkei.th.service.ChatService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for AI chat interactions.
 */
@Slf4j
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * Send a message to the AI assistant.
     *
     * <p>The assistant uses RAG (PGVector) + Tool Calling (HR tools) to answer.
     *
     * @param request the chat request containing the user's message
     * @return {@link ChatResponse} with AI answer and source references
     */
    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        log.info("[ChatController] POST /api/chat - message='{}'", request.getMessage());
        ChatResponse response = chatService.chat(request.getMessage());
        return ResponseEntity.ok(response);
    }
}
