package com.sio2.livraison.service;

import com.sio2.livraison.dto.LoginReponse;
import com.sio2.livraison.dto.LoginRequest;
import com.sio2.livraison.entity.Livreur;
import com.sio2.livraison.entity.Utilisateur;
import com.sio2.livraison.exception.IdentifiantsInvalidesException;
import com.sio2.livraison.repository.LivreurRepository;
import com.sio2.livraison.repository.UtilisateurRepository;
import com.sio2.livraison.security.TokenService;
import com.sio2.livraison.security.UtilisateurConnecte;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurs;
    private final LivreurRepository livreurs;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthService(UtilisateurRepository utilisateurs, LivreurRepository livreurs,
                       PasswordEncoder encoder, TokenService tokens) {
        this.utilisateurs = utilisateurs;
        this.livreurs = livreurs;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    public LoginReponse connecter(LoginRequest r) {
        Utilisateur u = utilisateurs.findByEmail(r.email().trim())
                .filter(Utilisateur::isActif)
                .filter(x -> motDePasseValide(x, r.motDePasse()))
                .orElseThrow(IdentifiantsInvalidesException::new);
        Long livreurId = livreurs.findByUtilisateurId(u.getId()).map(Livreur::getId).orElse(null);
        UtilisateurConnecte connecte = new UtilisateurConnecte(u.getId(), u.getNomComplet(), u.getEmail(), u.getRole().name(), livreurId);
        String token = tokens.creer(connecte);
        return new LoginReponse(token, u.getId(), u.getNomComplet(), u.getEmail(), u.getRole().name(), livreurId);
    }

    /**
     * Vérifie le mot de passe. Un mot de passe encore en clair en base (ex. compte ajouté par un script SQL
     * pendant que l'API tournait) est accepté une fois, puis remplacé aussitôt par son hachage BCrypt.
     */
    private boolean motDePasseValide(Utilisateur u, String saisi) {
        String stocke = u.getMotDePasse();
        if (stocke == null) {
            return false;
        }
        if (stocke.startsWith("$2")) {
            return encoder.matches(saisi, stocke);
        }
        boolean ok = MessageDigest.isEqual(stocke.getBytes(StandardCharsets.UTF_8), saisi.getBytes(StandardCharsets.UTF_8));
        if (ok) {
            try {
                utilisateurs.changerMotDePasse(u.getId(), encoder.encode(saisi));
            } catch (IllegalArgumentException ignored) {
                // mot de passe trop long pour BCrypt : la connexion reste acceptée, le hachage sera refait plus tard
            }
        }
        return ok;
    }
}
