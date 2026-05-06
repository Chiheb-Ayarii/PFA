# 🍣 Sushislamer - E-commerce Premium

Sushislamer est une application de commerce électronique moderne et élégante pour la commande de sushis, intégrant une intelligence artificielle pour assister les clients.

## ✨ Fonctionnalités

- **🛒 Expérience Client** : Catalogue complet de sushis, gestion du panier et historique des commandes.
- **👑 Dashboard Admin** : Gestion complète des produits, des utilisateurs et suivi des commandes en temps réel.
- **🤖 Assistant IA** : Chatbot intelligent intégré, propulsé par le modèle **Gemini 2.5 Flash** de Google, pour assister les clients en temps réel.
- **🎨 Design Premium** : Interface utilisateur soignée avec un thème sombre élégant et des contrastes optimisés.
- **👤 Navigation Dynamique** : Affichage personnalisé du nom de l'utilisateur et icônes de rôles (👑 pour Admin).
- **🔒 Sécurité** : Authentification sécurisée via Spring Security.

## 🛠️ Stack Technique

- **Backend** : Java 17, Spring Boot 3.2
- **Frontend** : Thymeleaf, Bootstrap 5, Vanilla CSS (Dark Theme)
- **Base de données** : PostgreSQL
- **Sécurité** : Spring Security 6
- **IA** : Google Gemini API (Modèle 2.5 Flash)

## 🚀 Installation & Configuration

1. **Cloner le projet** :
   ```bash
   git clone git@github.com:Chiheb-Ayarii/PFA.git
   cd "sushi e commerce"
   ```

2. **Configuration de la Base de Données** :
   - Assurez-vous que PostgreSQL est installé et créez une base nommée `sushidb`.
   - Copiez le fichier exemple :
     ```bash
     cp src/main/resources/application.properties.example src/main/resources/application.properties
     ```
   - Modifiez `application.properties` avec vos identifiants PostgreSQL.

3. **Clés d'API (Optionnel)** :
   - Ajoutez vos clés API Claude, OpenAI ou Gemini dans le fichier `application.properties` pour activer le Chatbot.

4. **Lancement** :
   ```bash
   ./mvnw spring-boot:run
   ```

## 🔐 Identifiants par défaut

- **Administrateur** : `admin@sushi.com` / `admin`
- **Utilisateurs** : Inscription libre via la page `/register`

---
*Projet réalisé dans le cadre du PFA - Sushislamer © 2024*
