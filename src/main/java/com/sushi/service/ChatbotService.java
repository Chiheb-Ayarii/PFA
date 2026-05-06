package com.sushi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.sushi.model.Product;
import com.sushi.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.HashMap;
import java.util.Map;

@Service
public class ChatbotService {

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    @Value("${openrouter.api.key:}")
    private String openRouterApiKey;

    @Value("${openrouter.model:google/gemini-2.0-flash-lite-preview-02-05:free}")
    private String openRouterModel;

    @Value("${chatbot.primary-provider:gemini}")
    private String primaryProvider;

    @Autowired
    private ProductService productService;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String getChatbotResponse(String userMessage) {
        try {
            if ("openrouter".equalsIgnoreCase(primaryProvider)) {
                return getOpenRouterResponse(userMessage);
            } else {
                return getGeminiResponse(userMessage);
            }
        } catch (Exception e) {
            System.err.println("Erreur Chatbot (" + primaryProvider + "): " + e.getMessage());
            // Fallback simple vers Gemini si OpenRouter échoue
            if ("openrouter".equalsIgnoreCase(primaryProvider) && geminiApiKey != null && !geminiApiKey.isEmpty()) {
                try { return getGeminiResponse(userMessage); } catch (Exception ex) { }
            }
            return "Désolé, je suis en pause pour le moment. Veuillez vérifier la configuration de l'API ! 🍣";
        }
    }

    private String getOpenRouterResponse(String userMessage) throws Exception {
        if (openRouterApiKey == null || openRouterApiKey.trim().isEmpty()) {
            throw new Exception("La clé API OpenRouter n'est pas configurée.");
        }

        String url = "https://openrouter.ai/api/v1/chat/completions";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + openRouterApiKey);
        headers.set("HTTP-Referer", "http://localhost:8080");
        headers.set("X-Title", "Sushislamer");

        String context = getSystemPrompt();

        Map<String, Object> body = new HashMap<>();
        body.put("model", openRouterModel);
        body.put("messages", java.util.List.of(
            Map.of("role", "system", "content", context),
            Map.of("role", "user", "content", userMessage)
        ));

        HttpEntity<String> request = new HttpEntity<>(objectMapper.writeValueAsString(body), headers);
        String response = restTemplate.postForObject(url, request, String.class);
        JsonNode jsonNode = objectMapper.readTree(response);
        return jsonNode.get("choices").get(0).get("message").get("content").asText();
    }

    private String getGeminiResponse(String userMessage) throws Exception {
        if (geminiApiKey == null || geminiApiKey.trim().isEmpty()) {
            throw new Exception("La clé API Gemini n'est pas configurée.");
        }

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + geminiApiKey;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String systemInstruction = getSystemPrompt();
        
        Map<String, Object> body = new HashMap<>();
        body.put("system_instruction", Map.of("parts", java.util.List.of(Map.of("text", systemInstruction))));
        body.put("contents", java.util.List.of(Map.of("parts", java.util.List.of(Map.of("text", userMessage)))));

        HttpEntity<String> request = new HttpEntity<>(objectMapper.writeValueAsString(body), headers);
        String response = restTemplate.postForObject(url, request, String.class);
        JsonNode jsonNode = objectMapper.readTree(response);
        return jsonNode.get("candidates").get(0).get("content").get("parts").get(0).get("text").asText();
    }

    private String getSystemPrompt() {
        StringBuilder menuInfo = new StringBuilder("\n\nMenu actuel :\n");
        for (Product p : productService.getAllProducts()) {
            menuInfo.append("- ").append(p.getName()).append(" (").append(p.getCategory()).append(") : ")
                    .append(p.getPrice()).append("€ - ").append(p.getDescription()).append("\n");
        }

        return "Tu es un assistant pour un restaurant de sushi e-commerce appelé 'Sushislamer'. " +
               "Sois amical, réponds en français de manière concise. " +
               "Utilise ce menu pour recommander des plats :\n" + menuInfo.toString();
    }
}