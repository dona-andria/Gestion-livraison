package com.sio2.livraison.controller;

import com.sio2.livraison.dto.LivreurDto;
import com.sio2.livraison.web.ApiController;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

/** Liste des livreurs (ADMIN et DISPATCHER). Les livreurs sont créés via Utilisateurs (rôle LIVREUR). */
@Controller
@RequestMapping("/livreurs")
public class LivreurController extends ApiController {

    public LivreurController(RestClient livraisonRestClient) {
        super(livraisonRestClient);
    }

    @GetMapping
    public String liste(Model model) {
        List<LivreurDto> livreurs = api.get().uri("/api/livreurs").retrieve()
                .body(new ParameterizedTypeReference<List<LivreurDto>>() {});
        model.addAttribute("livreurs", livreurs);
        return "livreurs/liste";
    }

    @PostMapping("/{id}/statut")
    public String statut(@PathVariable Long id, @RequestParam String statut, RedirectAttributes ra) {
        return executer(ra, "/livreurs", "Statut du livreur mis à jour.",
                () -> api.post().uri("/api/livreurs/{id}/statut", id).contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("statut", statut)).retrieve().toBodilessEntity());
    }
}
