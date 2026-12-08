package com.sio2.livraison.web;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Base des contrôleurs : accès à l'API et exécution d'une action avec message de succès ou d'erreur. */
public abstract class ApiController {

    protected final RestClient api;

    protected ApiController(RestClient api) {
        this.api = api;
    }

    /**
     * Exécute un appel à l'API puis redirige vers {@code cible}. Une erreur métier (400, 403, 404, 409)
     * est affichée sur la page de destination ; les autres erreurs sont gérées par GlobalExceptionHandler.
     */
    protected String executer(RedirectAttributes ra, String cible, String succes, Runnable action) {
        try {
            action.run();
            if (succes != null) {
                ra.addFlashAttribute("succes", succes);
            }
        } catch (RestClientResponseException e) {
            if (!ErreurApi.metier(e)) {
                throw e;
            }
            ra.addFlashAttribute("erreur", ErreurApi.message(e));
        }
        return "redirect:" + cible;
    }
}
