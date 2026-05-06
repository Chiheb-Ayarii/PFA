package com.sushi.controller;

import com.sushi.model.Order;
import com.sushi.model.Product;
import com.sushi.model.User;
import com.sushi.repository.OrderRepository;
import com.sushi.repository.ProductRepository;
import com.sushi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller pour le tableau de bord administrateur (CRUD complet).
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    public String adminDashboard(Model model) {
        List<User> users = userRepository.findAll();
        List<Order> orders = orderRepository.findAll();
        List<Product> products = productRepository.findAll();
        
        model.addAttribute("users", users);
        model.addAttribute("orders", orders);
        model.addAttribute("products", products);
        
        // Objet vide pour le formulaire d'ajout
        model.addAttribute("newProduct", new Product());
        
        return "admin";
    }

    // --- GESTION DES UTILISATEURS ---
    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        // Empêche la suppression de l'admin principal par sécurité
        User user = userRepository.findById(id).orElse(null);
        if (user != null && !"admin@sushi.com".equals(user.getEmail())) {
            userRepository.deleteById(id);
        }
        return "redirect:/admin";
    }

    // --- GESTION DES PRODUITS (STOCK) ---
    @PostMapping("/products/save")
    public String saveProduct(@ModelAttribute Product product) {
        productRepository.save(product);
        return "redirect:/admin";
    }

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
        return "redirect:/admin";
    }

    // --- GESTION DES COMMANDES ---
    @PostMapping("/orders/status/{id}")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            try {
                order.setStatus(Order.Status.valueOf(status));
                orderRepository.save(order);
            } catch (IllegalArgumentException e) {
                // Invalid status string
            }
        }
        return "redirect:/admin";
    }

    @PostMapping("/orders/delete/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderRepository.deleteById(id);
        return "redirect:/admin";
    }
}
