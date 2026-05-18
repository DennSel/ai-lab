package org.example.ailab.dto;

import lombok.Data;

@Data
public class ChatRequest {
    private String personality;
    private String messages;
    private String sessionId;
}
