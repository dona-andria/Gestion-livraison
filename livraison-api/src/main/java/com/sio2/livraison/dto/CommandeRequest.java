package com.sio2.livraison.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.sio2.livraison.entity.Priorite;
import com.sio2.livraison.entity.StatutCommande;
import com.sio2.livraison.entity.TailleColis;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;

/**
 * Création / modification d'une commande. Selon le rôle, l'API ignore certains champs :
 * un CLIENT ne choisit ni le client, ni le livreur, ni le statut.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CommandeRequest(
        Long clientId,
        Long livreurId,
        @NotBlank String adressePickup,
        @NotBlank String adresseLivraison,
        @PositiveOrZero Double poidsColis,
        TailleColis tailleColis,
        String typeColis,
        StatutCommande statut,
        Priorite priorite,
        LocalDateTime dateSouhaitee,
        @PositiveOrZero Double distanceKm,
        String notes) {}
