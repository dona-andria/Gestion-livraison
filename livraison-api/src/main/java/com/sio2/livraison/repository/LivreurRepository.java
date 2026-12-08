package com.sio2.livraison.repository;

import com.sio2.livraison.entity.Livreur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LivreurRepository extends JpaRepository<Livreur, Long> {
    Optional<Livreur> findByUtilisateurId(Long utilisateurId);
}
