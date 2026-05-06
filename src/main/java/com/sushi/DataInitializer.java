package com.sushi;

import com.sushi.model.Product;
import com.sushi.model.User;
import com.sushi.repository.ProductRepository;
import com.sushi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Initialise les données de base via JPA (admin + catalogue de produits).
 * S'exécute uniquement si la base est vide (premier démarrage).
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Créer le compte administrateur s'il n'existe pas
        if (!userRepository.existsByEmail("admin@sushi.com")) {
            User admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("System");
            admin.setEmail("admin@sushi.com");
            admin.setPassword(passwordEncoder.encode("admin"));
            admin.setRole("ROLE_ADMIN");
            userRepository.save(admin);
            System.out.println("✅ Compte administrateur créé : admin@sushi.com / admin");
        }

        // Insérer les produits via JPA uniquement si la table est vide
        if (productRepository.count() == 0) {
            List<Product> products = List.of(
                product("California Roll", "Maki avocat, surimi, concombre", "12.90",
                    "https://images.unsplash.com/photo-1562802378-063f18a62375?auto=format&fit=crop&w=400&q=80",
                    "MAKI", 100, true),
                product("Dragon Roll", "Anguille grillée, avocat, tempura", "16.90",
                    "https://images.unsplash.com/photo-1553621042-f6e147245754?auto=format&fit=crop&w=400&q=80",
                    "MAKI", 100, true),
                product("Spicy Tuna", "Thon épicé, concombre, sauce piment", "14.90",
                    "https://images.unsplash.com/photo-1579584425555-c3ce17fd4351?auto=format&fit=crop&w=400&q=80",
                    "MAKI", 100, false),
                product("Rainbow Roll", "Assortiment de poissons sur maki", "18.90",
                    "https://images.unsplash.com/photo-1583623025817-d180a2221d0a?auto=format&fit=crop&w=400&q=80",
                    "MAKI", 100, true),
                product("Nigiri Saumon x5", "Tranches de saumon frais sur riz", "13.90",
                    "https://images.unsplash.com/photo-1617196034183-421b4917c92d?auto=format&fit=crop&w=400&q=80",
                    "NIGIRI", 100, false),
                product("Nigiri Thon x5", "Tranches de thon frais sur riz", "14.90",
                    "https://images.unsplash.com/photo-1611143669185-af224c5e3252?auto=format&fit=crop&w=400&q=80",
                    "NIGIRI", 100, false),
                product("Temaki Saumon", "Cône d'algue, riz, saumon frais", "9.90",
                    "https://images.unsplash.com/photo-1558985250-27a406d64cb3?auto=format&fit=crop&w=400&q=80",
                    "TEMAKI", 100, false),
                product("Temaki Crevette", "Cône d'algue, riz, crevette tempura", "9.90",
                    "https://images.unsplash.com/photo-1558984920-53a51f845704?auto=format&fit=crop&w=400&q=80",
                    "TEMAKI", 100, false),
                product("Plateau Découverte", "Assortiment 24 pièces chef", "28.90",
                    "https://images.unsplash.com/photo-1611143669185-af224c5e3252?auto=format&fit=crop&w=400&q=80",
                    "PLATEAU", 100, true),
                product("Plateau Royal", "Assortiment 42 pièces premium", "34.90",
                    "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?auto=format&fit=crop&w=400&q=80",
                    "PLATEAU", 100, false)
            );
            productRepository.saveAll(products);
            System.out.println("✅ " + products.size() + " produits insérés dans le catalogue.");
        }
    }

    private Product product(String name, String desc, String price, String img,
                             String category, int stock, boolean featured) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(new BigDecimal(price));
        p.setImageUrl(img);
        p.setCategory(category);
        p.setStock(stock);
        p.setFeatured(featured);
        return p;
    }
}
