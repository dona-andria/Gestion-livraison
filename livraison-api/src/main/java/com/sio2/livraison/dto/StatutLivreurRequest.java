package com.sio2.livraison.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.sio2.livraison.entity.StatutLivreur;
import jakarta.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StatutLivreurRequest(@NotNull StatutLivreur statut) {}
