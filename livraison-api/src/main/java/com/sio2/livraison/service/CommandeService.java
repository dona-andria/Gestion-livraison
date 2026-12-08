package com.sio2.livraison.service;

import com.sio2.livraison.dto.CommandeRequest;
import com.sio2.livraison.dto.CommandeVue;
import com.sio2.livraison.entity.Commande;
import com.sio2.livraison.entity.Livreur;
import com.sio2.livraison.entity.Priorite;
import com.sio2.livraison.entity.StatutCommande;
import com.sio2.livraison.entity.StatutLivreur;
import com.sio2.livraison.entity.TailleColis;
import com.sio2.livraison.entity.Utilisateur;
import com.sio2.livraison.exception.AccesRefuseException;
import com.sio2.livraison.exception.ConflitException;
import com.sio2.livraison.exception.RequeteInvalideException;
import com.sio2.livraison.exception.RessourceIntrouvableException;
import com.sio2.livraison.repository.CommandeRepository;
import com.sio2.livraison.repository.LivreurRepository;
import com.sio2.livraison.repository.UtilisateurRepository;
import com.sio2.livraison.security.UtilisateurConnecte;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Règles par rôle :
 * - ADMIN / DISPATCHER : tout voir, créer, modifier, assigner ; seul l'ADMIN supprime.
 * - CLIENT : voir/créer ses commandes, modifier tant qu'elles sont EN_ATTENTE, les annuler.
 * - LIVREUR : voir les commandes qui lui sont assignées, les passer EN_COURS puis LIVREE.
 */
@Service
public class CommandeService {

    private final CommandeRepository repository;
    private final LivreurRepository livreurRepository;
    private final UtilisateurRepository utilisateurRepository;

    public CommandeService(CommandeRepository repository, LivreurRepository livreurRepository,
                           UtilisateurRepository utilisateurRepository) {
        this.repository = repository;
        this.livreurRepository = livreurRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // ------------------------------------------------------------------ lecture

    @Transactional(readOnly = true)
    public List<CommandeVue> lister(UtilisateurConnecte u) {
        List<Commande> liste = switch (u.role()) {
            case "ADMIN", "DISPATCHER" -> repository.findAllByOrderByDateCreationDesc();
            case "CLIENT" -> repository.findByClientIdOrderByDateCreationDesc(u.id());
            case "LIVREUR" -> u.livreurId() == null
                    ? List.<Commande>of()
                    : repository.findByLivreurIdOrderByDateCreationDesc(u.livreurId());
            default -> throw new AccesRefuseException("Rôle inconnu.");
        };
        return vues(liste);
    }

    @Transactional(readOnly = true)
    public CommandeVue consulter(Long id, UtilisateurConnecte u) {
        Commande c = trouver(id);
        verifierAcces(c, u);
        return vues(List.of(c)).get(0);
    }

    // ------------------------------------------------------------------ création

    @Transactional
    public CommandeVue creer(CommandeRequest r, UtilisateurConnecte u) {
        Commande c = new Commande();
        switch (u.role()) {
            case "ADMIN", "DISPATCHER" -> {
                c.setClientId(r.clientId());
                c.setLivreurId(r.livreurId());
                if (r.statut() != null) c.setStatut(r.statut());
            }
            case "CLIENT" -> {
                c.setClientId(u.id());
                c.setLivreurId(null);
                c.setStatut(StatutCommande.EN_ATTENTE);
            }
            default -> throw new AccesRefuseException("Votre rôle ne permet pas de créer une commande.");
        }
        copierChampsColis(c, r);
        c.setDateCreation(LocalDateTime.now());
        return finaliser(c, null);
    }

    // ------------------------------------------------------------------ modification

    @Transactional
    public CommandeVue modifier(Long id, CommandeRequest r, UtilisateurConnecte u) {
        Commande c = trouver(id);
        StatutCommande ancienStatut = c.getStatut();
        switch (u.role()) {
            case "ADMIN", "DISPATCHER" -> {
                if (r.clientId() != null) c.setClientId(r.clientId());
                c.setLivreurId(r.livreurId());
                if (r.statut() != null) c.setStatut(r.statut());
                copierChampsColis(c, r);
            }
            case "CLIENT" -> {
                verifierAcces(c, u);
                if (c.getStatut() != StatutCommande.EN_ATTENTE) {
                    throw new ConflitException("Cette commande ne peut plus être modifiée (statut : " + c.getStatut() + ").");
                }
                copierChampsColis(c, r);
            }
            default -> throw new AccesRefuseException("Votre rôle ne permet pas de modifier une commande.");
        }
        return finaliser(c, ancienStatut);
    }

    @Transactional
    public CommandeVue changerStatut(Long id, StatutCommande nouveau, UtilisateurConnecte u) {
        Commande c = trouver(id);
        StatutCommande ancien = c.getStatut();
        switch (u.role()) {
            case "ADMIN", "DISPATCHER" -> { }
            case "LIVREUR" -> {
                verifierAcces(c, u);
                boolean autorise = (ancien == StatutCommande.ASSIGNEE && nouveau == StatutCommande.EN_COURS)
                        || (ancien == StatutCommande.EN_COURS && nouveau == StatutCommande.LIVREE);
                if (!autorise) {
                    throw new ConflitException("Changement de statut non autorisé : " + ancien + " vers " + nouveau + ".");
                }
            }
            case "CLIENT" -> {
                verifierAcces(c, u);
                if (nouveau != StatutCommande.ANNULEE) {
                    throw new AccesRefuseException("Un client peut seulement annuler sa commande.");
                }
                if (ancien != StatutCommande.EN_ATTENTE && ancien != StatutCommande.ASSIGNEE) {
                    throw new ConflitException("Cette commande ne peut plus être annulée (statut : " + ancien + ").");
                }
            }
            default -> throw new AccesRefuseException("Rôle inconnu.");
        }
        c.setStatut(nouveau);
        return finaliser(c, ancien);
    }

    @Transactional
    public CommandeVue assigner(Long id, Long livreurId, UtilisateurConnecte u) {
        if (!("ADMIN".equals(u.role()) || "DISPATCHER".equals(u.role()))) {
            throw new AccesRefuseException("Seuls l'administrateur et le dispatcher peuvent assigner une commande.");
        }
        Commande c = trouver(id);
        if (c.getStatut() != StatutCommande.EN_ATTENTE && c.getStatut() != StatutCommande.ASSIGNEE) {
            throw new ConflitException("Impossible d'assigner une commande au statut " + c.getStatut() + ".");
        }
        if (!livreurRepository.existsById(livreurId)) {
            throw new RequeteInvalideException("Livreur introuvable : " + livreurId);
        }
        c.setLivreurId(livreurId);
        c.setStatut(StatutCommande.ASSIGNEE);
        c.setDateAssignation(LocalDateTime.now());
        return finaliser(c, StatutCommande.ASSIGNEE);
    }

    @Transactional
    public void supprimer(Long id, UtilisateurConnecte u) {
        if (!"ADMIN".equals(u.role())) {
            throw new AccesRefuseException("Seul l'administrateur peut supprimer une commande.");
        }
        trouver(id);
        repository.deleteById(id);
    }

    // ------------------------------------------------------------------ interne

    private Commande trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable : " + id));
    }

    private void verifierAcces(Commande c, UtilisateurConnecte u) {
        boolean ok = switch (u.role()) {
            case "ADMIN", "DISPATCHER" -> true;
            case "CLIENT" -> Objects.equals(c.getClientId(), u.id());
            case "LIVREUR" -> u.livreurId() != null && Objects.equals(c.getLivreurId(), u.livreurId());
            default -> false;
        };
        if (!ok) {
            throw new AccesRefuseException("Vous n'avez pas accès à cette commande.");
        }
    }

    private void copierChampsColis(Commande c, CommandeRequest r) {
        c.setAdressePickup(r.adressePickup());
        c.setAdresseLivraison(r.adresseLivraison());
        c.setPoidsColis(r.poidsColis());
        if (r.tailleColis() != null) c.setTailleColis(r.tailleColis());
        c.setTypeColis(r.typeColis());
        if (r.priorite() != null) c.setPriorite(r.priorite());
        c.setDateSouhaitee(r.dateSouhaitee());
        c.setDistanceKm(r.distanceKm());
        c.setNotes(r.notes());
    }

    /** Valide, complète, enregistre et applique les effets sur le livreur. */
    private CommandeVue finaliser(Commande c, StatutCommande ancienStatut) {
        if (c.getClientId() == null) {
            throw new RequeteInvalideException("Le client est obligatoire.");
        }
        Utilisateur client = utilisateurRepository.findById(c.getClientId())
                .orElseThrow(() -> new RequeteInvalideException("Client introuvable : " + c.getClientId()));
        c.setNomClient(client.getNomComplet());

        if (c.getLivreurId() != null && !livreurRepository.existsById(c.getLivreurId())) {
            throw new RequeteInvalideException("Livreur introuvable : " + c.getLivreurId());
        }
        if (c.getAdressePickup() == null || c.getAdressePickup().isBlank()
                || c.getAdresseLivraison() == null || c.getAdresseLivraison().isBlank()) {
            throw new RequeteInvalideException("Les adresses de ramassage et de livraison sont obligatoires.");
        }
        preparer(c);
        if (c.getLivreurId() == null
                && (c.getStatut() == StatutCommande.EN_COURS || c.getStatut() == StatutCommande.LIVREE)) {
            throw new RequeteInvalideException("Un livreur doit être assigné pour ce statut.");
        }

        Commande enregistree = repository.save(c);
        mettreAJourLivreur(ancienStatut, enregistree);
        return vues(List.of(enregistree)).get(0);
    }

    /** Valeurs par défaut, cohérence livreur/statut, coût et dates liées au statut. */
    private void preparer(Commande c) {
        if (c.getDistanceKm() == null || c.getDistanceKm() < 0) c.setDistanceKm(0.0);
        if (c.getStatut() == null) c.setStatut(StatutCommande.EN_ATTENTE);
        if (c.getPriorite() == null) c.setPriorite(Priorite.NORMALE);
        if (c.getTailleColis() == null) c.setTailleColis(TailleColis.PETIT);
        if (c.getDateCreation() == null) c.setDateCreation(LocalDateTime.now());

        if (c.getLivreurId() != null && c.getStatut() == StatutCommande.EN_ATTENTE) {
            c.setStatut(StatutCommande.ASSIGNEE);
        } else if (c.getLivreurId() == null && c.getStatut() == StatutCommande.ASSIGNEE) {
            c.setStatut(StatutCommande.EN_ATTENTE);
        }

        double cout = 1000 + 500 * c.getDistanceKm()
                + (c.getPriorite() == Priorite.URGENTE ? 800 : 0)
                + (c.getPriorite() == Priorite.FRAGILE ? 500 : 0);
        c.setCoutLivraison(Math.round(cout * 100.0) / 100.0);

        LocalDateTime maintenant = LocalDateTime.now();
        switch (c.getStatut()) {
            case ASSIGNEE -> {
                if (c.getDateAssignation() == null) c.setDateAssignation(maintenant);
            }
            case EN_COURS -> {
                if (c.getDateAssignation() == null) c.setDateAssignation(maintenant);
                if (c.getDateDebut() == null) c.setDateDebut(maintenant);
            }
            case LIVREE -> {
                if (c.getDateLivraison() == null) c.setDateLivraison(maintenant);
            }
            case ANNULEE -> {
                if (c.getDateAnnulation() == null) c.setDateAnnulation(maintenant);
            }
            default -> { }
        }
    }

    private void mettreAJourLivreur(StatutCommande ancien, Commande c) {
        if (c.getLivreurId() == null) return;
        Livreur l = livreurRepository.findById(c.getLivreurId()).orElse(null);
        if (l == null) return;
        StatutCommande nouveau = c.getStatut();
        if (nouveau == StatutCommande.EN_COURS && ancien != StatutCommande.EN_COURS) {
            l.setStatut(StatutLivreur.EN_LIVRAISON);
            livreurRepository.save(l);
        } else if (nouveau == StatutCommande.LIVREE && ancien != StatutCommande.LIVREE) {
            l.setNbLivraisons(l.getNbLivraisons() + 1);
            l.setStatut(StatutLivreur.DISPONIBLE);
            livreurRepository.save(l);
        } else if (nouveau == StatutCommande.ANNULEE && ancien == StatutCommande.EN_COURS) {
            l.setStatut(StatutLivreur.DISPONIBLE);
            livreurRepository.save(l);
        }
    }

    /** Convertit les commandes en vues, avec nom et téléphone du livreur (chargés en une fois). */
    private List<CommandeVue> vues(List<Commande> commandes) {
        Set<Long> ids = commandes.stream().map(Commande::getLivreurId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, Livreur> livreurs = ids.isEmpty() ? Map.of()
                : livreurRepository.findAllById(ids).stream().collect(Collectors.toMap(Livreur::getId, l -> l));
        List<Long> idsUtilisateurs = livreurs.values().stream().map(Livreur::getUtilisateurId).toList();
        Map<Long, Utilisateur> utilisateurs = idsUtilisateurs.isEmpty() ? Map.of()
                : utilisateurRepository.findAllById(idsUtilisateurs).stream()
                        .collect(Collectors.toMap(Utilisateur::getId, x -> x));
        return commandes.stream().map(c -> {
            Livreur l = c.getLivreurId() == null ? null : livreurs.get(c.getLivreurId());
            Utilisateur x = l == null ? null : utilisateurs.get(l.getUtilisateurId());
            return CommandeVue.de(c, x == null ? null : x.getNomComplet(), x == null ? null : x.getTelephone());
        }).toList();
    }
}
