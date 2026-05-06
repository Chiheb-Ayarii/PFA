package com.sushi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    /**
     * Page du chatbot
     * GET /chatbot
     */
    @GetMapping("/chatbot")
    public String chatbot() {
        return "chatbot";
    }
}