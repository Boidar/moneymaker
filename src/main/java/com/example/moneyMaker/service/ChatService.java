package com.example.moneyMaker.service;

import com.example.moneyMaker.dto.ChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate;

    public ChatService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ChatResponse getMultipleResponses(String prompt) {
        List<String> responses = new ArrayList<>();

        for (int i = 0; i < 6; i++) {
            try {
                String response = getSingleResponse(prompt);
                responses.add(response);
                Thread.sleep(200); // Небольшая задержка между запросами
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Request interrupted", e);
            } catch (Exception e) {
                responses.add("Error getting response: " + e.getMessage());
            }
        }

        return new ChatResponse(responses.subList(0, Math.min(3, responses.size())));
    }

    private String getSingleResponse(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        String requestBody = String.format("""
        {
            "model": "gpt-4",
            "messages": [{"role": "user", "content": "%s"}],
            "temperature": 0.7
        }
        """, prompt);

        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.POST,
                request,
                String.class);

        return response.getBody();
    }
}