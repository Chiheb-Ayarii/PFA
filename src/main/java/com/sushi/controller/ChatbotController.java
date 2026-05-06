package com.sushi.controller;

import com.sushi.service.ChatbotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = "*")
public class ChatbotController {

    @Autowired
    private ChatbotService chatbotService;

    /**
     * Endpoint pour envoyer un message au chatbot
     * POST /api/chatbot/message
     */
    @PostMapping("/message")
    public ResponseEntity<?> sendMessage(@RequestBody Map<String, String> request) {
        try {
            String userMessage = request.get("message");

            if (userMessage == null || userMessage.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Le message ne peut pas être vide"));
            }

            // Obtenir la réponse du chatbot
            String botResponse = chatbotService.getChatbotResponse(userMessage);

            // Retourner la réponse
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", botResponse));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Erreur serveur: " + e.getMessage(),
                    "success", false));
        }
    }

    /**
     * Endpoint de test pour vérifier que le chatbot fonctionne
     * GET /api/chatbot/ping
     */
    @GetMapping("/ping")
    public ResponseEntity<?> ping() {
        return ResponseEntity.ok(Map.of(
                "status", "ok",
                "message", "Le chatbot est prêt! 🤖"));
    }
}