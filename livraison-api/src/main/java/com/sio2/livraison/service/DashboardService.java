package com.sio2.livraison.service;

import com.sio2.livraison.dto.DashboardVue;
import com.sio2.livraison.entity.StatutCommande;
import com.sio2.livraison.repository.CommandeRepository;
import com.sio2.livraison.repository.LivreurRepository;
import com.sio2.livraison.repository.UtilisateurRepository;
import com.sio2.livraison.security.UtilisateurConnecte;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Chiffres du tableau de bord : globaux pour ADMIN/DISPATCHER, personnels pour CLIENT/LIVREUR. */
@Service
public class DashboardService {

    private final CommandeRepository commandes;
    private final LivreurRepository livreurs;
    private final UtilisateurRepository utilisateurs;

    public DashboardService(CommandeRepository commandes, LivreurRepository livreurs,
                            UtilisateurRepository utilisateurs) {
        this.commandes = commandes;
        this.livreurs = livreurs;
        this.utilisateurs = utilisateurs;
    }

    @Transactional(readOnly = true)
    public DashboardVue pour(UtilisateurConnecte u) {
        boolean staff = "ADMIN".equals(u.role()) || "DISPATCHER".equals(u.role());
        return new DashboardVue(
                total(u),
                parStatut(u, StatutCommande.EN_ATTENTE),
                parStatut(u, StatutCommande.ASSIGNEE),
                parStatut(u, StatutCommande.EN_COURS),
                parStatut(u, StatutCommande.LIVREE),
                staff ? livreurs.count() : null,
                "ADMIN".equals(u.role()) ? utilisateurs.count() : null);
    }

    private long total(UtilisateurConnecte u) {
        return switch (u.role()) {
            case "CLIENT" -> commandes.countByClientId(u.id());
            case "LIVREUR" -> commandes.countByLivreurId(idLivreur(u));
            default -> commandes.count();
        };
    }

    private long parStatut(UtilisateurConnecte u, StatutCommande statut) {
        return switch (u.role()) {
            case "CLIENT" -> commandes.countByClientIdAndStatut(u.id(), statut);
            case "LIVREUR" -> commandes.countByLivreurIdAndStatut(idLivreur(u), statut);
            default -> commandes.countByStatut(statut);
        };
    }

    private long idLivreur(UtilisateurConnecte u) {
        return u.livreurId() == null ? -1L : u.livreurId();
    }
}
