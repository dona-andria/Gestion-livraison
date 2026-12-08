package com.sio2.livraison.repository;

import com.sio2.livraison.entity.Commande;
import com.sio2.livraison.entity.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
    List<Commande> findAllByOrderByDateCreationDesc();
    List<Commande> findByClientIdOrderByDateCreationDesc(Long clientId);
    List<Commande> findByLivreurIdOrderByDateCreationDesc(Long livreurId);
    List<Commande> findByStatutOrderByDateCreationDesc(StatutCommande statut);

    long countByStatut(StatutCommande statut);
    long countByClientId(Long clientId);
    long countByClientIdAndStatut(Long clientId, StatutCommande statut);
    long countByLivreurId(Long livreurId);
    long countByLivreurIdAndStatut(Long livreurId, StatutCommande statut);
}
