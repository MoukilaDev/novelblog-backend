# NovelBlog API

*[Read in English (README.md)](./README.md)*

API REST sécurisée développée avec Spring Boot pour la gestion d'un blog (articles, catégories, commentaires et gestion des utilisateurs par rôles).

## 🛠️ Stack Technique

* **Langage :** Java 17+
* **Framework :** Spring Boot 3
* **Sécurité :** Spring Security (Authentification Stateless via JWT)
* **Base de données :** Spring Data JPA / Hibernate, H2 (profil `dev`)
* **Outils :** Maven, Git

## ✨ Fonctionnalités (V1)

* **Authentification & Autorisation :** Inscription, connexion avec génération de token JWT, contrôle d'accès basé sur les rôles (`USER`, `ADMIN`).
* **Gestion des Articles (`Posts`) :** Consultation publique, création/modification/suppression réservées aux administrateurs.
* **Catégories & Commentaires :** Organisation des articles par thèmes et système de commentaires liés aux utilisateurs.
* **Initialisation automatique :** Initialisation du compte administrateur au démarrage avec arrêt immédiat en cas d'échec, et chargement automatique de données d'exemple en mode `dev`.

## 🚀 Installation et Lancement

### 1. Prérequis
* JDK 17 ou supérieur
* Maven 3.8+

### 2. Variables d'environnement requises
L'application applique un démarrage sécurisé (*fail-fast*) et nécessite les variables suivantes avant le lancement :

```bash
JWT_SECRET=votre_cle_secrete_en_base64_assez_longue
ADMIN_USERNAME=adminTest
ADMIN_PASSWORD=votre_mot_de_passe_12_caracteres_min
ADMIN_EMAIL=admin@example.com
```

### 3. Démarrer l'application (Profil Dev)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## 📌 Principaux Endpoints

| Méthode | Endpoint | Accès | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Public | Authentification et récupération du token JWT |
| `POST` | `/api/users` | Public | Création d'un compte utilisateur |
| `GET` | `/api/posts` | Public | Récupérer la liste des articles |
| `POST` | `/api/posts` | `ADMIN` | Créer un nouvel article |
| `POST` | `/api/comments` | Authentifié | Ajouter un commentaire à un article |

## 🔒 Choix d'architecture & Limites connues (V1)

* **Cycle de vie des jetons :** En V1, l'authentification repose sur un seul JWT de courte durée, sans mécanisme de renouvellement ni liste noire côté serveur, afin de conserver une architecture légère et sans état. La rotation des jetons de rafraîchissement et l'invalidation des jetons lors d'un changement de mot de passe sont prévues pour la V2.
* **Base de données et console H2 :** La base H2 et sa console web sont activées uniquement pour le profil `dev`. En production, il faut utiliser une base de données relationnelle persistante.
* **Propriétés JPA :** Les options `spring.jpa.show-sql=true` et `spring.jpa.hibernate.ddl-auto=update` sont configurées pour faciliter le développement et doivent être revues avant la mise en production.
* **Configuration CORS :** Actuellement configurée pour le développement frontend local (`http://localhost:5173`), elle devra être mise à jour pour autoriser uniquement l'URL réelle du frontend en production.
* **Base de données :** La base H2 actuelle facilite le développement et doit être remplacée par une base de données relationnelle persistante en production.
* **`adminPassword.length()` :** Le mot de passe doit comporter au moins 8 caractères.
* **`show-sql` :** Cette propriété est définie sur `true` pour faciliter le développement et doit être revue avant la mise en production.
* **`DevDataInitializer`** doit être sécurisé ou limité aux environnements de développement.
* **Documentation de l'API :** Elle sera générée avec OpenAPI/Swagger et accessible à l'adresse `/api-docs`.
