package com.sio2.livraison.service;

import com.sio2.livraison.dto.InscriptionRequest;
import com.sio2.livraison.dto.UtilisateurRequest;
import com.sio2.livraison.entity.Livreur;
import com.sio2.livraison.entity.Role;
import com.sio2.livraison.entity.Utilisateur;
import com.sio2.livraison.exception.ConflitException;
import com.sio2.livraison.exception.RequeteInvalideException;
import com.sio2.livraison.exception.RessourceIntrouvableException;
import com.sio2.livraison.repository.LivreurRepository;
import com.sio2.livraison.repository.UtilisateurRepository;
import com.sio2.livraison.security.TokenService;
import com.sio2.livraison.security.UtilisateurConnecte;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UtilisateurService {

    private final UtilisateurRepository repository;
    private final LivreurRepository livreurRepository;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public UtilisateurService(UtilisateurRepository repository, LivreurRepository livreurRepository,
                              PasswordEncoder encoder, TokenService tokens) {
        this.repository = repository;
        this.livreurRepository = livreurRepository;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    @Transactional(readOnly = true)
    public List<Utilisateur> tous() {
        return repository.findAllByOrderByNomAscPrenomAsc();
    }

    @Transactional(readOnly = true)
    public List<Utilisateur> clientsActifs() {
        return repository.findByRoleAndActifTrueOrderByNomAsc(Role.CLIENT);
    }

    @Transactional(readOnly = true)
    public Utilisateur trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable : " + id));
    }

    /** Inscription publique : toujours un compte CLIENT. */
    @Transactional
    public Utilisateur inscrire(InscriptionRequest r) {
        verifierEmailLibre(r.email().trim(), null);
        Utilisateur u = new Utilisateur();
        u.setNom(r.nom().trim());
        u.setPrenom(r.prenom().trim());
        u.setEmail(r.email().trim());
        u.setMotDePasse(encoder.encode(r.motDePasse()));
        u.setRole(Role.CLIENT);
        u.setTelephone(vide(r.telephone()));
        u.setActif(true);
        return repository.save(u);
    }

    @Transactional
    public Utilisateur creer(UtilisateurRequest r) {
        verifierEmailLibre(r.email().trim(), null);
        verifierMotDePasse(r.motDePasse(), true);
        Utilisateur u = new Utilisateur();
        appliquer(u, r);
        u.setMotDePasse(encoder.encode(r.motDePasse()));
        Utilisateur enregistre = repository.save(u);
        creerLivreurSiBesoin(enregistre);
        return enregistre;
    }

    @Transactional
    public Utilisateur modifier(Long id, UtilisateurRequest r, UtilisateurConnecte admin) {
        Utilisateur u = trouver(id);
        verifierEmailLibre(r.email().trim(), id);
        boolean actif = r.actif() == null || r.actif();
        if (u.getId().equals(admin.id()) && (!actif || r.role() != Role.ADMIN)) {
            throw new RequeteInvalideException("Vous ne pouvez ni désactiver votre propre compte, ni changer votre propre rôle.");
        }
        boolean nouveauMdp = r.motDePasse() != null && !r.motDePasse().isBlank();
        if (nouveauMdp) verifierMotDePasse(r.motDePasse(), true);
        boolean sensible = !actif || r.role() != u.getRole() || nouveauMdp;

        appliquer(u, r);
        if (nouveauMdp) u.setMotDePasse(encoder.encode(r.motDePasse()));
        Utilisateur enregistre = repository.save(u);
        creerLivreurSiBesoin(enregistre);
        if (sensible) tokens.revoquerUtilisateur(id);
        return enregistre;
    }

    @Transactional
    public Utilisateur changerActif(Long id, boolean actif, UtilisateurConnecte admin) {
        Utilisateur u = trouver(id);
        if (u.getId().equals(admin.id()) && !actif) {
            throw new RequeteInvalideException("Vous ne pouvez pas désactiver votre propre compte.");
        }
        u.setActif(actif);
        Utilisateur enregistre = repository.save(u);
        if (!actif) tokens.revoquerUtilisateur(id);
        return enregistre;
    }

    // ------------------------------------------------------------------ interne

    private void appliquer(Utilisateur u, UtilisateurRequest r) {
        u.setNom(r.nom().trim());
        u.setPrenom(r.prenom().trim());
        u.setEmail(r.email().trim());
        u.setRole(r.role());
        u.setTelephone(vide(r.telephone()));
        u.setActif(r.actif() == null || r.actif());
    }

    private void creerLivreurSiBesoin(Utilisateur u) {
        if (u.getRole() == Role.LIVREUR && livreurRepository.findByUtilisateurId(u.getId()).isEmpty()) {
            Livreur l = new Livreur();
            l.setUtilisateurId(u.getId());
            livreurRepository.save(l);
        }
    }

    private void verifierEmailLibre(String email, Long idCourant) {
        repository.findByEmail(email).ifPresent(existant -> {
            if (idCourant == null || !existant.getId().equals(idCourant)) {
                throw new ConflitException("Cette adresse e-mail est déjà utilisée.");
            }
        });
    }

    private void verifierMotDePasse(String mdp, boolean obligatoire) {
        if (mdp == null || mdp.isBlank()) {
            if (obligatoire) throw new RequeteInvalideException("Le mot de passe est obligatoire.");
            return;
        }
        if (mdp.length() < 6 || mdp.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new RequeteInvalideException("Le mot de passe doit contenir entre 6 et 72 caractères.");
        }
    }

    private String vide(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
