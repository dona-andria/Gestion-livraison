package com.sio2.livraison.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

/** Affiche une page lisible quand l'API est arrêtée ou renvoie une erreur. */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceAccessException.class)
    public String apiInjoignable(ResourceAccessException e, Model model, HttpServletResponse response) {
        response.setStatus(HttpStatus.BAD_GATEWAY.value());
        model.addAttribute("titre", "API injoignable");
        model.addAttribute("message",
                "L'API REST ne répond pas. Vérifiez qu'elle est démarrée (livraison-api, port 8084) "
                + "et que MySQL est lancé, puis rechargez la page.");
        return "error/api";
    }

    @ExceptionHandler(RestClientResponseException.class)
    public String erreurApi(RestClientResponseException e, Model model,
                            HttpServletRequest request, HttpServletResponse response) {
        int statut = e.getStatusCode().value();
        if (statut == 401) {
            // jeton expiré ou API redémarrée : il faut se reconnecter
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            return "redirect:/login?expire";
        }
        response.setStatus(statut);
        model.addAttribute("titre", statut == 403 ? "Accès refusé" : "Erreur renvoyée par l'API (" + statut + ")");
        model.addAttribute("message", ErreurApi.message(e));
        return "error/api";
    }
}
