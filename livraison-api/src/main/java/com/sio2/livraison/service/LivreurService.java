package com.sio2.livraison.service;

import com.sio2.livraison.dto.LivreurVue;
import com.sio2.livraison.entity.Livreur;
import com.sio2.livraison.entity.StatutLivreur;
import com.sio2.livraison.entity.Utilisateur;
import com.sio2.livraison.exception.RessourceIntrouvableException;
import com.sio2.livraison.repository.LivreurRepository;
import com.sio2.livraison.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Les livreurs sont créés automatiquement quand un compte de rôle LIVREUR est créé (voir UtilisateurService). */
@Service
public class LivreurService {

    private final LivreurRepository repository;
    private final UtilisateurRepository utilisateurRepository;

    public LivreurService(LivreurRepository repository, UtilisateurRepository utilisateurRepository) {
        this.repository = repository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional(readOnly = true)
    public List<LivreurVue> tous() {
        List<Livreur> livreurs = repository.findAll();
        Map<Long, Utilisateur> utilisateurs = utilisateurRepository
                .findAllById(livreurs.stream().map(Livreur::getUtilisateurId).toList()).stream()
                .collect(Collectors.toMap(Utilisateur::getId, u -> u));
        return livreurs.stream()
                .map(l -> LivreurVue.de(l, utilisateurs.get(l.getUtilisateurId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public LivreurVue un(Long id) {
        Livreur l = trouver(id);
        return LivreurVue.de(l, utilisateurRepository.findById(l.getUtilisateurId()).orElse(null));
    }

    @Transactional
    public LivreurVue changerStatut(Long id, StatutLivreur statut) {
        Livreur l = trouver(id);
        l.setStatut(statut);
        repository.save(l);
        return LivreurVue.de(l, utilisateurRepository.findById(l.getUtilisateurId()).orElse(null));
    }

    private Livreur trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livreur introuvable : " + id));
    }
}
