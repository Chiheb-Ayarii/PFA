package com.sushi.repository;

import com.sushi.model.CartItem;
import com.sushi.model.Product;
import com.sushi.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité CartItem.
 */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    Optional<CartItem> findByUserAndProduct(User user, Product product);
    void deleteByUser(User user);
    int countByUser(User user);
}
