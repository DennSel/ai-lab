package org.example.ailab.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.reset;

@SpringBootTest
@AutoConfigureMockMvc
@EnableWireMock({
        @ConfigureWireMock(
                name = "openrouter",
                baseUrlProperties = "openrouter.api.url"
        )
})
class ChatControllerTest {

    @Autowired
    private MockMvcTester mockMvcTester;

    private static final String MOCK_AI_RESPONSE = """
            {
              "choices": [{
                "message": {
                  "role": "assistant",
                  "content": "A test message"
                }
              }]
            }
            """;

    @BeforeEach
    void resetWireMock() {
        reset();
    }

    @Test
    void shouldReturnAiReply() {
        stubFor(post("/chat/completions")
                .willReturn(okJson(MOCK_AI_RESPONSE)));

        assertThat(mockMvcTester
                .post()
                .uri("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "personality": "coder",
                            "messages": "Testing",
                            "sessionId": "test-session-1"
                        }
                        """))
                .hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.reply", r -> assertThat(r).isNotNull())
                .hasPathSatisfying("$.sessionId", s -> assertThat(s).isEqualTo("test-session-1"));
    }

    @Test
    void shouldFallbackToAssistantWhenUnknownPersonality() {
        stubFor(post("/chat/completions")
                .willReturn(okJson(MOCK_AI_RESPONSE)));

        assertThat(mockMvcTester
                .post()
                .uri("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "personality": "unknown",
                            "messages": "Testing",
                            "sessionId": "test-session-2"
                        }
                        """))
                .hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.reply", r -> assertThat(r).isNotNull());
    }

    @Test
    void shouldReturnEmptyHistoryForNewSession() {
        assertThat(mockMvcTester
                .get()
                .uri("/api/v1/chat/history"))
                .hasStatus(HttpStatus.OK)
                .bodyJson()
                .isEqualTo("[]");
    }

    @Test
    void shouldStartNewChat() {
        assertThat(mockMvcTester
                .post()
                .uri("/api/v1/chat/new"))
                .hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.reply", r -> assertThat(r).isNotNull());
    }

    @Test
    void shouldRetryOnServerError() {
        // Try 1: 503, Try 2: 200
        stubFor(post("/chat/completions")
                .inScenario("retry-test")
                .whenScenarioStateIs("Started")
                .willReturn(serviceUnavailable())
                .willSetStateTo("second-attempt"));

        stubFor(post("/chat/completions")
                .inScenario("retry-test")
                .whenScenarioStateIs("second-attempt")
                .willReturn(okJson(MOCK_AI_RESPONSE)));

        assertThat(mockMvcTester
                .post()
                .uri("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "personality": "assistant",
                            "messages": "Testing",
                            "sessionId": "retry-session"
                        }
                        """))
                .hasStatus(HttpStatus.OK)
                .bodyJson()
                .hasPathSatisfying("$.reply", r -> assertThat(r).isNotNull());

        verify(2, postRequestedFor(urlEqualTo("/chat/completions")));
    }
}