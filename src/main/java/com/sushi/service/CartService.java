package com.sushi.service;

import com.sushi.model.CartItem;
import com.sushi.model.Product;
import com.sushi.model.User;
import com.sushi.repository.CartItemRepository;
import com.sushi.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service gérant le panier.
 */
@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    /**
     * Ajoute un produit au panier.
     */
    @Transactional
    public void addToCart(User user, Long productId, int quantity) {
        Product product = productRepository.findById(productId).orElseThrow();
        Optional<CartItem> existingItem = cartItemRepository.findByUserAndProduct(user, product);

        if (existingItem.isPresent()) {
            CartItem cartItem = existingItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            cartItemRepository.save(cartItem);
        } else {
            CartItem newItem = new CartItem();
            newItem.setUser(user);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            cartItemRepository.save(newItem);
        }
    }

    /**
     * Met à jour la quantité d'un article.
     */
    @Transactional
    public void updateQuantity(Long cartItemId, int quantity, User user) {
        CartItem cartItem = cartItemRepository.findById(cartItemId).orElseThrow();
        if (cartItem.getUser().getId().equals(user.getId())) {
            if (quantity <= 0) {
                cartItemRepository.delete(cartItem);
            } else {
                cartItem.setQuantity(quantity);
                cartItemRepository.save(cartItem);
            }
        }
    }

    /**
     * Supprime un article du panier.
     */
    @Transactional
    public void removeFromCart(Long cartItemId, User user) {
        CartItem cartItem = cartItemRepository.findById(cartItemId).orElseThrow();
        if (cartItem.getUser().getId().equals(user.getId())) {
            cartItemRepository.delete(cartItem);
        }
    }

    /**
     * Récupère les articles du panier d'un utilisateur.
     */
    public List<CartItem> getCartItems(User user) {
        return cartItemRepository.findByUser(user);
    }

    /**
     * Vide le panier d'un utilisateur.
     */
    @Transactional
    public void clearCart(User user) {
        cartItemRepository.deleteByUser(user);
    }

    /**
     * Compte le nombre d'articles dans le panier.
     */
    public int getCartCount(User user) {
        if (user == null) return 0;
        return cartItemRepository.countByUser(user);
    }
}
