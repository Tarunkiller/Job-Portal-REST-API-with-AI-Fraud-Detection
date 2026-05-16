package com.hexagon.jobportal.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hexagon.jobportal.config.AnthropicConfig;
import com.hexagon.jobportal.dto.ClaudeVerificationResult;
import com.hexagon.jobportal.entity.JobListing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ClaudeApiServiceTest {

    @Mock
    private AnthropicConfig config;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private WebClient.Builder webClientBuilder;

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private ClaudeApiService claudeApiService;

    @BeforeEach
    void setUp() {
        when(config.getUrl()).thenReturn("http://api.anthropic.com");
        when(config.getKey()).thenReturn("test-key");
        
        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.defaultHeader(anyString(), anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
    }

    @Test
    void analyzeJobListing_apiFailure_returnsFallbackResult() {
        JobListing job = new JobListing();
        job.setId(1L);
        job.setTitle("Test Job");

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.bodyValue(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.error(new RuntimeException("API Error")));

        ClaudeVerificationResult result = claudeApiService.analyzeJobListing(job);

        assertNotNull(result);
        assertEquals(0, result.getRiskScore());
        assertEquals("LOW", result.getRiskLevel());
        assertEquals("REVIEW", result.getRecommendation());
    }
}
