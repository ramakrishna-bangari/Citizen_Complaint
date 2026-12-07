package com.ccms.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeminiServiceTest {

    @Mock
    private ChatClient chatClient;
    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;
    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    private GeminiService geminiService;

    @BeforeEach
    void setUp() {
        geminiService = new GeminiService(chatClient, new ObjectMapper());
    }

    @Test
    void classifyComplaint_parsesMarkdownFencedJsonResponse() {
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn("""
                ```json
                {"valid": true, "department": "WATER_SUPPLY", "problemType": "PIPELINE_DAMAGE", "priority": "HIGH"}
                ```
                """);

        GeminiResponse response = geminiService.classifyComplaint(
                GeminiRequest.builder().title("Broken pipe").description("Water pipe burst on street").build()
        );

        assertTrue(response.getValid());
        assertEquals("WATER_SUPPLY", response.getDepartment());
        assertEquals("PIPELINE_DAMAGE", response.getProblemType());
        assertEquals("HIGH", response.getPriority());
    }

    @Test
    void classifyComplaint_fallsBackSafelyOnApiTimeoutOrException() {
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenThrow(new RuntimeException("429 Too Many Requests"));

        GeminiResponse response = geminiService.classifyComplaint(
                GeminiRequest.builder().title("Streetlight off").description("Street light pole damaged near park").build()
        );

        assertTrue(response.getValid());
        assertEquals("STREET_LIGHTING_ELECTRICAL", response.getDepartment());
        assertEquals("ELECTRICAL_INFRASTRUCTURE_DAMAGE", response.getProblemType());
        assertEquals("MEDIUM", response.getPriority());
    }

    @Test
    void classifyComplaint_fallsBackSafelyOnMalformedResponse() {
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn("Sorry, I cannot process this right now.");

        GeminiResponse response = geminiService.classifyComplaint(
                GeminiRequest.builder().title("Garbage pile").description("Uncollected kachra near market").build()
        );

        assertTrue(response.getValid());
        assertEquals("SANITATION_SOLID_WASTE", response.getDepartment());
        assertEquals("GARBAGE_ACCUMULATION", response.getProblemType());
    }

    @Test
    void classifyComplaint_handlesNullRequestSafely() {
        GeminiResponse response = geminiService.classifyComplaint(null);

        assertFalse(response.getValid());
        assertNull(response.getDepartment());
    }
}
