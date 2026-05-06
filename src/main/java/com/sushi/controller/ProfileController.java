package com.sushi.controller;

import com.sushi.model.User;
import com.sushi.service.CartService;
import com.sushi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller pour la gestion du profil.
 */
@Controller
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private CartService cartService;

    @GetMapping
    public String viewProfile(Model model, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        model.addAttribute("user", user);
        model.addAttribute("cartCount", cartService.getCartCount(user));
        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(@RequestParam String firstName,
                                @RequestParam String lastName,
                                @RequestParam String phone,
                                @RequestParam String address,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        userService.updateUserProfile(authentication.getName(), firstName, lastName, phone, address);
        redirectAttributes.addFlashAttribute("successMessage", "Profil mis à jour avec succès.");
        return "redirect:/profile";
    }
}
