package com.sio2.livraison.dto;

import com.sio2.livraison.entity.Commande;

import java.time.LocalDateTime;

/** Commande telle qu'elle est renvoyée par l'API, avec le nom et le téléphone du livreur. */
public record CommandeVue(Long id, Long clientId, Long livreurId, String nomClient,
                          String adressePickup, String adresseLivraison, Double poidsColis,
                          String tailleColis, String typeColis, String statut, String priorite,
                          LocalDateTime dateSouhaitee, LocalDateTime dateCreation,
                          LocalDateTime dateAssignation, LocalDateTime dateDebut,
                          LocalDateTime dateLivraison, LocalDateTime dateAnnulation,
                          Double distanceKm, Double coutLivraison, String notes,
                          String livreurNom, String livreurTelephone) {

    public static CommandeVue de(Commande c, String livreurNom, String livreurTelephone) {
        return new CommandeVue(c.getId(), c.getClientId(), c.getLivreurId(), c.getNomClient(),
                c.getAdressePickup(), c.getAdresseLivraison(), c.getPoidsColis(),
                c.getTailleColis() == null ? null : c.getTailleColis().name(), c.getTypeColis(),
                c.getStatut().name(), c.getPriorite().name(),
                c.getDateSouhaitee(), c.getDateCreation(), c.getDateAssignation(), c.getDateDebut(),
                c.getDateLivraison(), c.getDateAnnulation(),
                c.getDistanceKm(), c.getCoutLivraison(), c.getNotes(),
                livreurNom, livreurTelephone);
    }
}
