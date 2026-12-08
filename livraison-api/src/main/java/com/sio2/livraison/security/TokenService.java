package com.sio2.livraison.security;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Jetons de session opaques, gardés en mémoire. Un redémarrage de l'API déconnecte tout le monde
 * (l'interface Thymeleaf redirige alors vers la page de connexion).
 */
@Service
public class TokenService {

    private static final Duration DUREE = Duration.ofHours(8);

    private record Session(UtilisateurConnecte utilisateur, Instant expiration) {}

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public String creer(UtilisateurConnecte utilisateur) {
        purger();
        byte[] octets = new byte[32];
        random.nextBytes(octets);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
        sessions.put(token, new Session(utilisateur, Instant.now().plus(DUREE)));
        return token;
    }

    public Optional<UtilisateurConnecte> trouver(String token) {
        Session s = sessions.get(token);
        if (s == null) {
            return Optional.empty();
        }
        if (s.expiration().isBefore(Instant.now())) {
            sessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(s.utilisateur());
    }

    public void revoquer(String token) {
        sessions.remove(token);
    }

    /** À appeler quand un compte est désactivé, change de rôle ou de mot de passe. */
    public void revoquerUtilisateur(Long utilisateurId) {
        sessions.values().removeIf(s -> s.utilisateur().id().equals(utilisateurId));
    }

    private void purger() {
        Instant maintenant = Instant.now();
        sessions.values().removeIf(s -> s.expiration().isBefore(maintenant));
    }
}
