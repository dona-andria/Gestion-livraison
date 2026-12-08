package com.sio2.livraison.controller;

import com.sio2.livraison.dto.ActifRequest;
import com.sio2.livraison.dto.ClientVue;
import com.sio2.livraison.dto.UtilisateurRequest;
import com.sio2.livraison.dto.UtilisateurVue;
import com.sio2.livraison.security.Securite;
import com.sio2.livraison.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Gestion des comptes : réservée à l'ADMIN (sauf /clients, aussi ouvert au DISPATCHER). */
@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurRestController {

    private final UtilisateurService service;

    public UtilisateurRestController(UtilisateurService service) {
        this.service = service;
    }

    @GetMapping
    public List<UtilisateurVue> tous() {
        return service.tous().stream().map(UtilisateurVue::de).toList();
    }

    @GetMapping("/clients")
    public List<ClientVue> clients() {
        return service.clientsActifs().stream().map(ClientVue::de).toList();
    }

    @GetMapping("/{id}")
    public UtilisateurVue un(@PathVariable Long id) {
        return UtilisateurVue.de(service.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurVue creer(@Valid @RequestBody UtilisateurRequest r) {
        return UtilisateurVue.de(service.creer(r));
    }

    @PutMapping("/{id}")
    public UtilisateurVue modifier(@PathVariable Long id, @Valid @RequestBody UtilisateurRequest r) {
        return UtilisateurVue.de(service.modifier(id, r, Securite.courant()));
    }

    @PostMapping("/{id}/actif")
    public UtilisateurVue actif(@PathVariable Long id, @Valid @RequestBody ActifRequest r) {
        return UtilisateurVue.de(service.changerActif(id, r.actif(), Securite.courant()));
    }
}
