package com.rikkei.th.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for incoming chat requests.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    @NotBlank(message = "Message must not be blank")
    private String message;

    /**
     * Optional conversation ID for session tracking (future enhancement).
     */
    private String conversationId;
}
