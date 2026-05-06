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
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller pour le catalogue de produits (menu).
 */
@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private CartService cartService;

    @GetMapping("/menu")
    public String menu(@RequestParam(required = false) String category, Model model, Authentication authentication) {
        if (category != null && !category.isEmpty()) {
            model.addAttribute("products", productService.getProductsByCategory(category));
        } else {
            model.addAttribute("products", productService.getAllProducts());
        }
        
        model.addAttribute("category", category);
        
        if (authentication != null && authentication.isAuthenticated() && !authentication.getName().equals("anonymousUser")) {
            User user = userService.findByEmail(authentication.getName());
            model.addAttribute("cartCount", cartService.getCartCount(user));
        }
        
        return "menu";
    }
}
