package com.sushi.service;

import com.sushi.model.Product;
import com.sushi.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service pour la gestion des produits.
 */
@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    /**
     * Récupère tous les produits.
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Récupère les produits par catégorie.
     */
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    /**
     * Récupère les produits mis en avant.
     */
    public List<Product> getFeaturedProducts() {
        return productRepository.findByFeaturedTrue();
    }

    /**
     * Récupère un produit par ID.
     */
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }
}
