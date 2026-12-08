package com.sio2.livraison.web;

import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

public final class ErreurApi {
    private ErreurApi() {}

    /** Extrait le champ « message » de la réponse JSON de l'API, sinon le texte brut. */
    public static String message(RestClientResponseException e) {
        try {
            Map<?, ?> corps = e.getResponseBodyAs(Map.class);
            if (corps != null && corps.get("message") != null) {
                return String.valueOf(corps.get("message"));
            }
        } catch (Exception ignored) {
            // corps non JSON : on retombe sur le texte brut
        }
        String brut = e.getResponseBodyAsString();
        return (brut == null || brut.isBlank()) ? e.getStatusText() : brut;
    }

    /** Erreurs « métier » (données refusées, accès refusé, introuvable, conflit) : affichées à l'utilisateur. */
    public static boolean metier(RestClientResponseException e) {
        int s = e.getStatusCode().value();
        return s == 400 || s == 403 || s == 404 || s == 409;
    }
}
