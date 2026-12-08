# Livraison — API REST et interface Thymeleaf séparées

Le projet est séparé en deux applications Spring Boot indépendantes :

- `livraison-api` : API REST, Spring Data JPA et MySQL, port **8084**.
- `livraison-thymeleaf` : interface web Thymeleaf, qui appelle l'API REST, port **8083**.

Les deux projets partagent la même base MySQL `gestion_livraison`. Les formulaires Thymeleaf n'accèdent jamais directement à la base : ils appellent l'API HTTP.

## 1. Prérequis
- JDK 17+
- MySQL 8+
- Maven (ou le wrapper Maven `mvnw` fourni dans chaque projet)

## 2. Préparer la base
Dans MySQL :
```sql
CREATE DATABASE gestion_livraison CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
Importer ensuite le schéma et les données de départ : `livraison-api/database/gestion_livraison.sql` (il crée notamment l'utilisateur n°1, nécessaire pour créer des commandes).

Les identifiants MySQL sont dans `livraison-api/src/main/resources/application.properties`. Par défaut : utilisateur `livraison_user`, mot de passe `Livraison2026!`. Pour utiliser d'autres identifiants (par exemple `root`), définir les variables d'environnement `DB_URL`, `DB_USER`, `DB_PASSWORD` ou modifier le fichier.

## 3. Lancer l'API (terminal 1)
```bash
cd livraison-api
chmod +x mvnw
./mvnw spring-boot:run
```
API disponible sur `http://localhost:8084`. Tous les endpoints (sauf connexion et inscription) exigent l'en-tête `Authorization: Bearer <jeton>`.
- Authentification : `POST /api/auth/login`, `POST /api/auth/inscription` (compte CLIENT), `POST /api/auth/logout`, `GET /api/auth/moi`
- Commandes : `GET /api/commandes` (filtrée selon le rôle), `GET /api/commandes/{id}`, `POST /api/commandes`, `PUT /api/commandes/{id}`, `POST /api/commandes/{id}/statut`, `POST /api/commandes/{id}/assigner`, `DELETE /api/commandes/{id}`
- Livreurs (ADMIN, DISPATCHER) : `GET /api/livreurs`, `GET /api/livreurs/{id}`, `POST /api/livreurs/{id}/statut`
- Utilisateurs (ADMIN) : `GET/POST /api/utilisateurs`, `GET/PUT /api/utilisateurs/{id}`, `POST /api/utilisateurs/{id}/actif` ; `GET /api/utilisateurs/clients` (ADMIN, DISPATCHER)
- `GET /api/dashboard` (chiffres du tableau de bord, adaptés au rôle)

## 4. Lancer Thymeleaf (terminal 2)
Depuis la racine extraite de l'archive :
```bash
cd livraison-thymeleaf
chmod +x mvnw
./mvnw spring-boot:run
```
Ouvrir `http://localhost:8083`. Lancer l'API **avant** l'interface : si l'API est arrêtée, une page d'erreur explicite s'affiche.

Si l'API utilise une autre adresse, définir `LIVRAISON_API_URL`, ou modifier `livraison.api.url` dans `livraison-thymeleaf/src/main/resources/application.properties`.

## Architecture
```text
Navigateur
    |
    v
livraison-thymeleaf :8083
  contrôleurs MVC -> RestClient HTTP -> API REST :8084
                                      contrôleurs REST
                                          |
                                        Services
                                          |
                                  Spring Data JPA
                                          |
                                        MySQL
```

## À savoir
Il reste à ajouter des tests d'intégration. Ne déployez pas ce projet publiquement tel quel (voir les limites dans la section suivante).

## Comptes, rôles et sécurité

Toutes les pages demandent une connexion (`/login`). Un client peut créer lui-même son compte (`/inscription`) ; les autres comptes sont créés par l'administrateur (menu **Utilisateurs**).

| Rôle | Ce qu'il peut faire |
|---|---|
| **ADMIN** | Tout : commandes (création, modification, suppression, assignation), livreurs, gestion des comptes (création, modification, activation/désactivation). |
| **DISPATCHER** | Voir toutes les commandes, les créer, les modifier, les assigner à un livreur, changer le statut des livreurs. Pas de suppression, pas de gestion des comptes. |
| **CLIENT** | Voir et créer **ses** commandes, les modifier tant qu'elles sont « En attente », les annuler (avant le départ du livreur). |
| **LIVREUR** | Voir **ses** livraisons (commandes assignées), les passer « En cours » puis « Livrée ». |

Comptes de départ :
- `admin@livraison.mg` / `admin123` : créé automatiquement au premier démarrage de l'API s'il n'existe aucun administrateur (**à changer**).
- Pour tester les autres rôles : importer `livraison-api/database/comptes_demo.sql` (dispatcher, livreur, client ; mots de passe indiqués dans le fichier), puis redémarrer l'API.

Fonctionnement :
- L'API vérifie l'e-mail et le mot de passe (BCrypt), puis renvoie un jeton. L'interface Thymeleaf garde ce jeton dans la session de l'utilisateur et l'envoie à l'API à chaque appel (`Authorization: Bearer ...`).
- **Les droits sont appliqués par l'API** (règles dans `SecurityConfig` et `CommandeService`), pas seulement par l'interface : un client ne peut pas lire la commande d'un autre, même en appelant l'API directement.
- Les jetons sont gardés en mémoire côté API : redémarrer l'API déconnecte les utilisateurs (ils sont renvoyés vers `/login`). Désactiver un compte ou changer son rôle/mot de passe invalide ses sessions.
- Les mots de passe encore en clair en base sont hachés automatiquement au démarrage de l'API.
- Créer un compte de rôle LIVREUR crée automatiquement sa fiche livreur.

Limites connues (projet pédagogique) : pas de protection CSRF sur l'interface Thymeleaf, pas de HTTPS, jetons non conservés après redémarrage de l'API, calcul du coût fixe (sans la table `tarif`).


## Organisation du code (identique à celle du projet Parking)

**`livraison-api`** (`com.sio2.livraison`)
- `entity` : entités JPA et énumérations (`Role`, `StatutCommande`, `Priorite`, `TailleColis`, `StatutLivreur`).
- `repository` : accès aux données (Spring Data).
- `dto` : objets échangés avec l'extérieur. `…Request` pour ce qui entre, `…Vue` pour ce qui sort (l'API ne renvoie jamais directement les entités ni les mots de passe).
- `service` : règles métier et droits par rôle (`CommandeService`, `LivreurService`, `UtilisateurService`, `DashboardService`, `AuthService`).
- `controller` : points d'entrée REST (`…RestController`).
- `security` : jetons, filtre, règles d'accès (`SecurityConfig`) et données initiales.
- `exception` : erreurs métier transformées en réponses JSON `{"message": "..."}`.
- `database/` : scripts SQL.

**`livraison-thymeleaf`** (`com.sio2.livraison`)
- `config` : client HTTP vers l'API et intercepteur de sécurité.
- `controller` : un contrôleur par module (tableau de bord, commandes, livreurs, utilisateurs, connexion), tous basés sur `web/ApiController` (messages de succès ou d'erreur après chaque action).
- `dto` : objets reçus de l'API et formulaires.
- `security` : utilisateur de session et contrôle d'accès par rôle.
- `web` : gestion des erreurs de l'API.
- `templates/` : `fragments/layout.html` (barre de navigation, messages, pied de page), `dashboard/<rôle>.html`, puis `<module>/liste.html`, `form.html`, `detail.html`.
