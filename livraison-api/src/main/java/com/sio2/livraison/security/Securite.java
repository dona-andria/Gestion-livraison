package com.sio2.livraison.security;

import com.sio2.livraison.exception.AccesRefuseException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class Securite {
    private Securite() {}

    public static UtilisateurConnecte courant() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a != null && a.getPrincipal() instanceof UtilisateurConnecte u) {
            return u;
        }
        throw new AccesRefuseException("Authentification requise.");
    }
}
