package com.sio2.livraison.dto;

public record LoginReponse(String token, Long id, String nomComplet, String email, String role, Long livreurId) {}
