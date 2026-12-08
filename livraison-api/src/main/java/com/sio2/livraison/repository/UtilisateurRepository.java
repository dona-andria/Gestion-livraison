package com.sio2.livraison.repository;

import com.sio2.livraison.entity.Role;
import com.sio2.livraison.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmail(String email);
    boolean existsByRole(Role role);
    List<Utilisateur> findAllByOrderByNomAscPrenomAsc();
    List<Utilisateur> findByRoleAndActifTrueOrderByNomAsc(Role role);

    /** Mise à jour directe du mot de passe (sans revalider toute l'entité). */
    @Modifying
    @Transactional
    @Query("update Utilisateur u set u.motDePasse = :mdp where u.id = :id")
    int changerMotDePasse(@Param("id") Long id, @Param("mdp") String mdp);
}
