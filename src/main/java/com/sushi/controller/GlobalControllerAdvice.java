package com.sushi.controller;

import com.sushi.model.User;
import com.sushi.service.CartService;
import com.sushi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Injecte automatiquement le prénom de l'utilisateur connecté
 * dans le modèle de TOUTES les pages (user ET admin).
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private UserService userService;

    @Autowired
    private CartService cartService;

    @ModelAttribute
    public void addLoggedInUserToModel(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() 
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            User user = userService.findByEmail(authentication.getName());
            if (user != null) {
                model.addAttribute("loggedInFirstName", user.getFirstName());
                model.addAttribute("loggedInRole", user.getRole());
                model.addAttribute("cartCount", cartService.getCartCount(user));
            }
        }
    }
}
