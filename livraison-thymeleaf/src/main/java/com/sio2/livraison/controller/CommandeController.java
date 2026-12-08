package com.sio2.livraison.controller;

import com.sio2.livraison.dto.ClientDto;
import com.sio2.livraison.dto.CommandeDto;
import com.sio2.livraison.dto.LivreurDto;
import com.sio2.livraison.security.SessionUser;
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

/**
 * Les droits sont appliqués par l'API (chaque appel porte le jeton de l'utilisateur) ;
 * ce contrôleur adapte l'affichage au rôle et relaie les messages d'erreur.
 */
@Controller
@RequestMapping("/commandes")
public class CommandeController extends ApiController {

    public CommandeController(RestClient livraisonRestClient) {
        super(livraisonRestClient);
    }

    @GetMapping
    public String liste(Model model) {
        List<CommandeDto> commandes = api.get().uri("/api/commandes").retrieve()
                .body(new ParameterizedTypeReference<List<CommandeDto>>() {});
        model.addAttribute("commandes", commandes);
        return "commandes/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(@SessionAttribute(SessionUser.CLE) SessionUser user, Model model) {
        CommandeDto c = new CommandeDto();
        c.setStatut("EN_ATTENTE");
        c.setPriorite("NORMALE");
        c.setTailleColis("PETIT");
        model.addAttribute("commande", c);
        ajouterListes(user, model);
        return "commandes/form";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, @SessionAttribute(SessionUser.CLE) SessionUser user, Model model) {
        model.addAttribute("commande", api.get().uri("/api/commandes/{id}", id).retrieve().body(CommandeDto.class));
        ajouterListes(user, model);
        return "commandes/detail";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @SessionAttribute(SessionUser.CLE) SessionUser user, Model model) {
        model.addAttribute("commande", api.get().uri("/api/commandes/{id}", id).retrieve().body(CommandeDto.class));
        ajouterListes(user, model);
        return "commandes/form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@SessionAttribute(SessionUser.CLE) SessionUser user,
                              @ModelAttribute("commande") CommandeDto commande,
                              Model model, RedirectAttributes ra) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("clientId", commande.getClientId());
        corps.put("livreurId", commande.getLivreurId());
        corps.put("adressePickup", commande.getAdressePickup());
        corps.put("adresseLivraison", commande.getAdresseLivraison());
        corps.put("poidsColis", commande.getPoidsColis());
        corps.put("tailleColis", commande.getTailleColis());
        corps.put("typeColis", commande.getTypeColis());
        corps.put("statut", commande.getStatut());
        corps.put("priorite", commande.getPriorite());
        corps.put("distanceKm", commande.getDistanceKm());
        corps.put("notes", commande.getNotes());
        try {
            if (commande.getId() == null) {
                api.post().uri("/api/commandes").contentType(MediaType.APPLICATION_JSON)
                        .body(corps).retrieve().toBodilessEntity();
            } else {
                api.put().uri("/api/commandes/{id}", commande.getId()).contentType(MediaType.APPLICATION_JSON)
                        .body(corps).retrieve().toBodilessEntity();
            }
        } catch (RestClientResponseException e) {
            if (!ErreurApi.metier(e)) throw e;
            model.addAttribute("erreur", ErreurApi.message(e));
            ajouterListes(user, model);
            return "commandes/form";
        }
        ra.addFlashAttribute("succes", "Commande enregistrée.");
        return "redirect:/commandes";
    }

    @PostMapping("/{id}/statut")
    public String statut(@PathVariable Long id, @RequestParam String statut, RedirectAttributes ra) {
        return executer(ra, "/commandes/" + id, "Statut mis à jour.",
                () -> api.post().uri("/api/commandes/{id}/statut", id).contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("statut", statut)).retrieve().toBodilessEntity());
    }

    @PostMapping("/{id}/assigner")
    public String assigner(@PathVariable Long id, @RequestParam Long livreurId, RedirectAttributes ra) {
        return executer(ra, "/commandes/" + id, "Livreur assigné.",
                () -> api.post().uri("/api/commandes/{id}/assigner", id).contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("livreurId", livreurId)).retrieve().toBodilessEntity());
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        return executer(ra, "/commandes", "Commande supprimée.",
                () -> api.delete().uri("/api/commandes/{id}", id).retrieve().toBodilessEntity());
    }

    /** Listes déroulantes (clients, livreurs) : uniquement pour ADMIN et DISPATCHER. */
    private void ajouterListes(SessionUser user, Model model) {
        model.addAttribute("staff", user.isStaff());
        if (user.isStaff()) {
            model.addAttribute("clients", api.get().uri("/api/utilisateurs/clients").retrieve()
                    .body(new ParameterizedTypeReference<List<ClientDto>>() {}));
            model.addAttribute("livreurs", api.get().uri("/api/livreurs").retrieve()
                    .body(new ParameterizedTypeReference<List<LivreurDto>>() {}));
        }
    }
}
