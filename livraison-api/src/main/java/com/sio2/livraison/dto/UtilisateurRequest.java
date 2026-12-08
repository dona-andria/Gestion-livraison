package com.sio2.livraison.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.sio2.livraison.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Création/modification d'un compte par l'administrateur. motDePasse facultatif en modification. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UtilisateurRequest(
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Size(max = 100) String prenom,
        @NotBlank @Email @Size(max = 150) String email,
        String motDePasse,
        @NotNull Role role,
        @Size(max = 20) String telephone,
        Boolean actif) {}
