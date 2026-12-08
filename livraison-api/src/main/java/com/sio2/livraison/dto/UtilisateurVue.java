package com.sio2.livraison.dto;

import com.sio2.livraison.entity.Utilisateur;

import java.time.LocalDateTime;

/** Représentation publique d'un utilisateur : ne contient jamais le mot de passe. */
public record UtilisateurVue(Long id, String nom, String prenom, String email, String role,
                             String telephone, boolean actif, LocalDateTime dateCreation, String nomComplet) {
    public static UtilisateurVue de(Utilisateur u) {
        return new UtilisateurVue(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getRole().name(),
                u.getTelephone(), u.isActif(), u.getDateCreation(), u.getNomComplet());
    }
}
