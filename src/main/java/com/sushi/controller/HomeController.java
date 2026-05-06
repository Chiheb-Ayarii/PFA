package com.sushi.controller;

import com.sushi.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller pour la page d'accueil.
 */
@Controller
public class HomeController {

    @Autowired
    private ProductService productService;

    @GetMapping("/")
    public String home(Model model, Authentication authentication) {
        model.addAttribute("featuredProducts", productService.getFeaturedProducts());
        return "index";
    }
}
