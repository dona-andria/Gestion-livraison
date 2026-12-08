package com.sio2.livraison.controller;

import com.sio2.livraison.dto.LivreurVue;
import com.sio2.livraison.dto.StatutLivreurRequest;
import com.sio2.livraison.service.LivreurService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/livreurs")
public class LivreurRestController {

    private final LivreurService service;

    public LivreurRestController(LivreurService service) {
        this.service = service;
    }

    @GetMapping
    public List<LivreurVue> tous() {
        return service.tous();
    }

    @GetMapping("/{id}")
    public LivreurVue un(@PathVariable Long id) {
        return service.un(id);
    }

    @PostMapping("/{id}/statut")
    public LivreurVue statut(@PathVariable Long id, @Valid @RequestBody StatutLivreurRequest r) {
        return service.changerStatut(id, r.statut());
    }
}
