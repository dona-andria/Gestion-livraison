package com.sio2.livraison.controller;

import com.sio2.livraison.dto.InscriptionForm;
import com.sio2.livraison.dto.LoginReponse;
import com.sio2.livraison.security.SessionUser;
import com.sio2.livraison.web.ErreurApi;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class AuthController {

    private final RestClient api;

    public AuthController(RestClient livraisonRestClient) {
        this.api = livraisonRestClient;
    }

    @GetMapping("/login")
    public String formulaire(@SessionAttribute(name = SessionUser.CLE, required = false) SessionUser user) {
        return user != null ? "redirect:/dashboard" : "login";
    }

    @PostMapping("/login")
    public String connecter(@RequestParam String email, @RequestParam String motDePasse,
                            HttpServletRequest request, Model model) {
        LoginReponse r;
        try {
            r = api.post().uri("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("email", email, "motDePasse", motDePasse))
                    .retrieve()
                    .body(LoginReponse.class);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 401 || e.getStatusCode().value() == 400) {
                model.addAttribute("erreur", "Adresse e-mail ou mot de passe incorrect.");
                return "login";
            }
            throw e;
        }
        if (r == null || r.getToken() == null) {
            model.addAttribute("erreur", "Réponse inattendue de l'API.");
            return "login";
        }
        HttpSession ancienne = request.getSession(false);
        if (ancienne != null) {
            ancienne.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(SessionUser.CLE,
                new SessionUser(r.getId(), r.getNomComplet(), r.getEmail(), r.getRole(), r.getLivreurId(), r.getToken()));
        return "redirect:/dashboard";
    }

    @PostMapping("/logout")
    public String deconnecter(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            try {
                api.post().uri("/api/auth/logout").retrieve().toBodilessEntity();
            } catch (RestClientException ignored) {
                // l'API est peut-être arrêtée : on ferme quand même la session locale
            }
            session.invalidate();
        }
        return "redirect:/login?deconnecte";
    }

    @GetMapping("/inscription")
    public String inscription(Model model) {
        model.addAttribute("inscription", new InscriptionForm());
        return "inscription";
    }

    @PostMapping("/inscription")
    public String inscrire(@ModelAttribute("inscription") InscriptionForm form,
                           @RequestParam String motDePasse, @RequestParam String confirmation, Model model) {
        if (!motDePasse.equals(confirmation)) {
            model.addAttribute("erreur", "Les deux mots de passe ne correspondent pas.");
            return "inscription";
        }
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("nom", form.getNom());
        corps.put("prenom", form.getPrenom());
        corps.put("email", form.getEmail());
        corps.put("motDePasse", motDePasse);
        corps.put("telephone", form.getTelephone());
        try {
            api.post().uri("/api/auth/inscription")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corps)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().is4xxClientError()) {
                model.addAttribute("erreur", ErreurApi.message(e));
                return "inscription";
            }
            throw e;
        }
        return "redirect:/login?inscrit";
    }

    @GetMapping("/acces-refuse")
    public String accesRefuse(HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        return "error/403";
    }
}
