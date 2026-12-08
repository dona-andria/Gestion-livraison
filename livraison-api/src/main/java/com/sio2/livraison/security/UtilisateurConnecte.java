package com.sio2.livraison.security;

/** Utilisateur identifié par son jeton. livreurId n'est renseigné que pour le rôle LIVREUR. */
public record UtilisateurConnecte(Long id, String nomComplet, String email, String role, Long livreurId) {}
