package com.sio2.livraison.dto;

import com.sio2.livraison.entity.Livreur;
import com.sio2.livraison.entity.Utilisateur;

import java.time.LocalDateTime;

public record LivreurVue(Long id, Long utilisateurId, String nomComplet, String email, String telephone,
                         String statut, int nbLivraisons, Double noteMoyenne,
                         Double latitude, Double longitude, LocalDateTime dateInscription) {
    public static LivreurVue de(Livreur l, Utilisateur u) {
        return new LivreurVue(l.getId(), l.getUtilisateurId(),
                u == null ? null : u.getNomComplet(), u == null ? null : u.getEmail(),
                u == null ? null : u.getTelephone(),
                l.getStatut().name(), l.getNbLivraisons(), l.getNoteMoyenne(),
                l.getLatitude(), l.getLongitude(), l.getDateInscription());
    }
}
