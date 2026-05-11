package org.example.ailab.dto;

public class ChatRequest {
    private String personality;
    private String messages;
    private String sessionId;

    public ChatRequest() {
    }

    public ChatRequest(String personality, String messages, String sessionId) {
        this.personality = personality;
        this.messages = messages;
        this.sessionId = sessionId;
    }

    public String getPersonality() {
        return personality;
    }

    public void setPersonality(String personality) {
        this.personality = personality;
    }

    public String getMessages() {
        return messages;
    }

    public void setMessages(String messages) {
        this.messages = messages;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
