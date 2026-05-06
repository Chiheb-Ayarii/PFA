package com.sushi.controller;

import com.sushi.model.User;
import com.sushi.service.CartService;
import com.sushi.service.ProductService;
import com.sushi.service.UserService;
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

    @Autowired
    private UserService userService;

    @Autowired
    private CartService cartService;

    @GetMapping("/")
    public String home(Model model, Authentication authentication) {
        model.addAttribute("featuredProducts", productService.getFeaturedProducts());
        
        if (authentication != null && authentication.isAuthenticated() && !authentication.getName().equals("anonymousUser")) {
            User user = userService.findByEmail(authentication.getName());
            model.addAttribute("cartCount", cartService.getCartCount(user));
        }
        
        return "index";
    }
}
