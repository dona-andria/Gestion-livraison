package com.sio2.livraison.controller;

import com.sio2.livraison.dto.AssignationRequest;
import com.sio2.livraison.dto.CommandeRequest;
import com.sio2.livraison.dto.CommandeVue;
import com.sio2.livraison.dto.StatutCommandeRequest;
import com.sio2.livraison.security.Securite;
import com.sio2.livraison.service.CommandeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
public class CommandeRestController {

    private final CommandeService service;

    public CommandeRestController(CommandeService service) {
        this.service = service;
    }

    @GetMapping
    public List<CommandeVue> toutes() {
        return service.lister(Securite.courant());
    }

    @GetMapping("/{id}")
    public CommandeVue une(@PathVariable Long id) {
        return service.consulter(id, Securite.courant());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeVue creer(@Valid @RequestBody CommandeRequest r) {
        return service.creer(r, Securite.courant());
    }

    @PutMapping("/{id}")
    public CommandeVue modifier(@PathVariable Long id, @Valid @RequestBody CommandeRequest r) {
        return service.modifier(id, r, Securite.courant());
    }

    @PostMapping("/{id}/statut")
    public CommandeVue statut(@PathVariable Long id, @Valid @RequestBody StatutCommandeRequest r) {
        return service.changerStatut(id, r.statut(), Securite.courant());
    }

    @PostMapping("/{id}/assigner")
    public CommandeVue assigner(@PathVariable Long id, @Valid @RequestBody AssignationRequest r) {
        return service.assigner(id, r.livreurId(), Securite.courant());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id, Securite.courant());
    }
}
