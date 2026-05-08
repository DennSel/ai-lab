package org.example.ailab.dto;

public class ChatRequest {
    private String personality;
    private String model;
    private String messages;

    public ChatRequest(String personality, String model, String messages) {
        this.personality = personality;
        this.model = model;
        this.messages = messages;
    }

    public String getPersonality() {
        return personality;
    }

    public void setPersonality(String personality) {
        this.personality = personality;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getMessages() {
        return messages;
    }

    public void setMessages(String messages) {
        this.messages = messages;
    }
}
