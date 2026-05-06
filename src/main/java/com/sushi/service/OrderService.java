package com.sushi.service;

import com.sushi.model.CartItem;
import com.sushi.model.Order;
import com.sushi.model.OrderItem;
import com.sushi.model.User;
import com.sushi.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service gérant les commandes.
 */
@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartService cartService;

    /**
     * Crée une commande à partir du panier de l'utilisateur.
     */
    @Transactional
    public Order createOrder(User user) {
        List<CartItem> cartItems = cartService.getCartItems(user);
        
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Le panier est vide");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(Order.Status.EN_ATTENTE);
        order.setDeliveryAddress(user.getAddress());

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(item.getProduct());
            orderItem.setProductName(item.getProduct().getName());
            orderItem.setUnitPrice(item.getProduct().getPrice());
            orderItem.setQuantity(item.getQuantity());
            
            order.getItems().add(orderItem);
            total = total.add(orderItem.getSubtotal());
        }

        order.setTotalAmount(total);

        Order savedOrder = orderRepository.save(order);
        
        // Vide le panier après commande
        cartService.clearCart(user);

        return savedOrder;
    }

    /**
     * Récupère l'historique des commandes d'un utilisateur.
     */
    public List<Order> getUserOrders(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }
}
