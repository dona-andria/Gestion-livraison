package com.sio2.livraison.security;

import com.sio2.livraison.entity.Role;
import com.sio2.livraison.entity.Utilisateur;
import com.sio2.livraison.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Au démarrage :
 * - hache (BCrypt) les mots de passe encore en clair (ex. le compte admin du script SQL) ;
 * - crée un compte administrateur par défaut si aucun n'existe.
 */
@Component
public class DonneesInitiales implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DonneesInitiales.class);

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encoder;

    public DonneesInitiales(UtilisateurRepository utilisateurs, PasswordEncoder encoder) {
        this.utilisateurs = utilisateurs;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        for (Utilisateur u : utilisateurs.findAll()) {
            String mdp = u.getMotDePasse();
            if (mdp != null && !mdp.startsWith("$2")) {
                try {
                    utilisateurs.changerMotDePasse(u.getId(), encoder.encode(mdp));
                    LOG.info("Mot de passe haché pour {}", u.getEmail());
                } catch (IllegalArgumentException e) {
                    LOG.warn("Mot de passe non convertible pour {} : {}", u.getEmail(), e.getMessage());
                }
            }
        }
        if (!utilisateurs.existsByRole(Role.ADMIN)) {
            Utilisateur admin = new Utilisateur();
            admin.setNom("Admin");
            admin.setPrenom("Système");
            admin.setEmail("admin@livraison.mg");
            admin.setMotDePasse(encoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            admin.setActif(true);
            utilisateurs.save(admin);
            LOG.warn("Compte administrateur créé : admin@livraison.mg / admin123 — changez ce mot de passe.");
        }
    }
}
