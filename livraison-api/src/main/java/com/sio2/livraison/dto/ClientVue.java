package com.sio2.livraison.dto;

import com.sio2.livraison.entity.Utilisateur;

public record ClientVue(Long id, String nomComplet, String email) {
    public static ClientVue de(Utilisateur u) {
        return new ClientVue(u.getId(), u.getNomComplet(), u.getEmail());
    }
}
