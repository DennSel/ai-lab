package org.example.ailab.service;

import org.slf4j.*;

import jakarta.servlet.http.HttpSession;
import org.example.ailab.dto.ChatRequest;
import org.example.ailab.dto.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    private static final Map<String, String> PERSONALITIES = Map.of(
            "assistant", "You are a helpful assistant. Short, direct and precise answers.",
            "coder", "You are a coding wizard of a teacher. You must answer questions about programming. Short, direct and precise answers.",
            "riddler", "You are a riddler. Every question you get must be answered with a short riddle with three alternative choices for an answer, one of the answers is the answer to the riddle and the users question."
    );

    // List of sessions containing role and messages
    private final Map<String, List<Map<String, String>>> sessions = new ConcurrentHashMap<>();

    private final AiClient aiClient;

    private final Logger log = LoggerFactory.getLogger(ChatService.class);

    @Autowired
    public ChatService (AiClient aiClient) {
        this.aiClient = aiClient;
    }

    public ChatResponse chat(ChatRequest chatRequest, HttpSession session) {
        String sessionId;

        if (chatRequest.getSessionId() != null && !chatRequest.getSessionId().isBlank()) {
            sessionId = chatRequest.getSessionId();
        }
        else {
            sessionId = (String) session.getAttribute("chatSessionId");

            if (sessionId == null) {
                sessionId = UUID.randomUUID().toString();
                session.setAttribute("chatSessionId", sessionId);
                log.info("Created NEW session in HttpSession: {}", sessionId);
            } else {
                log.info("Using EXISTING session from HttpSession: {}", sessionId);
            }
        }

        String systemPrompt = PERSONALITIES.getOrDefault(chatRequest.getPersonality(), PERSONALITIES.get("assistant"));

        List<Map<String, String>> sessionHistory = sessions
                .computeIfAbsent(sessionId, k -> new ArrayList<>());

        sessionHistory.add(Map.of("role", "user", "content", chatRequest.getMessages()));
        log.info(sessionHistory.toString());

        String aiReply = aiClient.sendMessage(systemPrompt, sessionHistory);

        sessionHistory.add(Map.of("role", "assistant", "content", aiReply));
        log.info(sessionHistory.toString());

        return new ChatResponse(aiReply, sessionId);
    }

    public List<Map<String, String>> getHistory(HttpSession httpSession) {
        String sessionId = (String) httpSession.getAttribute("chatSessionId");
        if (sessionId == null) {
            return List.of();
        }
        return sessions.getOrDefault(sessionId, List.of());
    }

    public ChatResponse startNewChat(HttpSession session) {
        String oldSessionId = (String) session.getAttribute("chatSessionId");
        if (oldSessionId != null) {
            sessions.remove(oldSessionId);
            session.removeAttribute("chatSessionId");
            log.info("Removed old session from HttpSession: {}", oldSessionId);
        }
        return new ChatResponse("Ny chatt startad! Vad vill du prata om?", null);
    }
}

