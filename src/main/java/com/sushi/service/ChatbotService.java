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

    @Value("${gemini.api.key:}") // On lira la clé depuis application.properties
    private String geminiApiKey;

    @Autowired
    private ProductService productService;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String getChatbotResponse(String userMessage) {
        try {
            return getGeminiResponse(userMessage);
        } catch (Exception e) {
            System.err.println("Erreur Chatbot: " + e.getMessage());
            return "Désolé, je suis en pause pour le moment. Veuillez vérifier que votre clé API gratuite est bien configurée ! 🍣";
        }
    }

    private String getGeminiResponse(String userMessage) throws Exception {
        if (geminiApiKey == null || geminiApiKey.trim().isEmpty()) {
            throw new Exception("La clé API Gemini n'est pas configurée.");
        }

        // URL de l'API Gemini 2.5 Flash
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + geminiApiKey;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Récupérer le menu dynamiquement
        StringBuilder menuInfo = new StringBuilder("\n\nVoici le menu actuel du restaurant :\n");
        for (Product p : productService.getAllProducts()) {
            menuInfo.append("- ").append(p.getName()).append(" (").append(p.getCategory()).append(") : ")
                    .append(p.getPrice()).append("€ - ").append(p.getDescription()).append("\n");
        }

        // Construction du payload pour Gemini
        String systemInstruction = "Tu es un assistant pour un restaurant de sushi e-commerce appelé 'Sushislamer'. " +
            "Sois amical, très court dans tes réponses, et réponds toujours en français. " +
            "Utilise les informations du menu ci-dessous pour recommander des plats ou donner les prix si l'utilisateur le demande. Ne dis pas explicitement que je t'ai donné ce menu.\n" + menuInfo.toString();
        
        Map<String, Object> body = new HashMap<>();
        
        // Instructions système (le rôle du bot)
        body.put("system_instruction", Map.of(
            "parts", java.util.List.of(Map.of("text", systemInstruction))
        ));

        // Message de l'utilisateur
        body.put("contents", java.util.List.of(
            Map.of("parts", java.util.List.of(Map.of("text", userMessage)))
        ));

        HttpEntity<String> request = new HttpEntity<>(objectMapper.writeValueAsString(body), headers);

        try {
            String response = restTemplate.postForObject(url, request, String.class);
            JsonNode jsonNode = objectMapper.readTree(response);
            
            // Extraction de la réponse: jsonNode.candidates[0].content.parts[0].text
            return jsonNode.get("candidates").get(0)
                           .get("content").get("parts").get(0)
                           .get("text").asText();
        } catch (Exception e) {
            System.out.println("Erreur API: " + e.getMessage());
            throw e;
        }
    }
}