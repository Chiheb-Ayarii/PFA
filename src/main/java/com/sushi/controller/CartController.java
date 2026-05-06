package com.sushi.controller;

import com.sushi.model.CartItem;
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

import java.math.BigDecimal;
import java.util.List;

/**
 * Controller pour la gestion du panier.
 */
@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String viewCart(Model model, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        List<CartItem> cartItems = cartService.getCartItems(user);
        
        BigDecimal total = cartItems.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartTotal", total);
        model.addAttribute("cartCount", cartService.getCartCount(user));
        
        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId, @RequestParam(defaultValue = "1") int quantity, 
                            Authentication authentication, RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(authentication.getName());
        cartService.addToCart(user, productId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Produit ajouté au panier.");
        return "redirect:/menu";
    }

    @PostMapping("/update")
    public String updateCart(@RequestParam Long cartItemId, @RequestParam int quantity, 
                             Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        cartService.updateQuantity(cartItemId, quantity, user);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long cartItemId, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        cartService.removeFromCart(cartItemId, user);
        return "redirect:/cart";
    }
}
