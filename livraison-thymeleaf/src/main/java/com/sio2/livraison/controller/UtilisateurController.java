package com.sio2.livraison.controller;

import com.sio2.livraison.dto.UtilisateurDto;
import com.sio2.livraison.web.ApiController;
import com.sio2.livraison.web.ErreurApi;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Gestion des comptes (réservée à l'administrateur, voir AuthInterceptor et l'API). */
@Controller
@RequestMapping("/utilisateurs")
public class UtilisateurController extends ApiController {

    public UtilisateurController(RestClient livraisonRestClient) {
        super(livraisonRestClient);
    }

    @GetMapping
    public String liste(Model model) {
        List<UtilisateurDto> comptes = api.get().uri("/api/utilisateurs").retrieve()
                .body(new ParameterizedTypeReference<List<UtilisateurDto>>() {});
        model.addAttribute("comptes", comptes);
        return "utilisateurs/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(@RequestParam(required = false) String role, Model model) {
        UtilisateurDto dto = new UtilisateurDto();
        dto.setRole(role != null ? role : "CLIENT");
        model.addAttribute("compte", dto);
        return "utilisateurs/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("compte", api.get().uri("/api/utilisateurs/{id}", id).retrieve().body(UtilisateurDto.class));
        return "utilisateurs/form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@ModelAttribute("compte") UtilisateurDto dto,
                              @RequestParam(required = false) String motDePasse,
                              Model model, RedirectAttributes ra) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("nom", dto.getNom());
        corps.put("prenom", dto.getPrenom());
        corps.put("email", dto.getEmail());
        corps.put("motDePasse", motDePasse == null || motDePasse.isBlank() ? null : motDePasse);
        corps.put("role", dto.getRole());
        corps.put("telephone", dto.getTelephone());
        corps.put("actif", dto.getActif() == null || dto.getActif());
        try {
            if (dto.getId() == null) {
                api.post().uri("/api/utilisateurs").contentType(MediaType.APPLICATION_JSON)
                        .body(corps).retrieve().toBodilessEntity();
            } else {
                api.put().uri("/api/utilisateurs/{id}", dto.getId()).contentType(MediaType.APPLICATION_JSON)
                        .body(corps).retrieve().toBodilessEntity();
            }
        } catch (RestClientResponseException e) {
            if (!ErreurApi.metier(e)) throw e;
            model.addAttribute("erreur", ErreurApi.message(e));
            return "utilisateurs/form";
        }
        ra.addFlashAttribute("succes", "Compte enregistré.");
        return "redirect:/utilisateurs";
    }

    @PostMapping("/{id}/actif")
    public String actif(@PathVariable Long id, @RequestParam boolean actif, RedirectAttributes ra) {
        return executer(ra, "/utilisateurs", actif ? "Compte réactivé." : "Compte désactivé.",
                () -> api.post().uri("/api/utilisateurs/{id}/actif", id).contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("actif", actif)).retrieve().toBodilessEntity());
    }
}
