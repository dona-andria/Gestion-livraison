package com.sio2.livraison.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 100)
    private String prenom;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "mot_de_passe", nullable = false, length = 255)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.CLIENT;

    @Column(length = 30)
    private String telephone;

    @Column(nullable = false)
    private boolean actif = true;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();

    public Utilisateur() {}

    public String getNomComplet() {
        return ((prenom == null ? "" : prenom + " ") + (nom == null ? "" : nom)).trim();
    }

    public Long getId() { return id; } public void setId(Long v) { id = v; }
    public String getNom() { return nom; } public void setNom(String v) { nom = v; }
    public String getPrenom() { return prenom; } public void setPrenom(String v) { prenom = v; }
    public String getEmail() { return email; } public void setEmail(String v) { email = v; }
    public String getMotDePasse() { return motDePasse; } public void setMotDePasse(String v) { motDePasse = v; }
    public Role getRole() { return role; } public void setRole(Role v) { role = v; }
    public String getTelephone() { return telephone; } public void setTelephone(String v) { telephone = v; }
    public boolean isActif() { return actif; } public void setActif(boolean v) { actif = v; }
    public LocalDateTime getDateCreation() { return dateCreation; } public void setDateCreation(LocalDateTime v) { dateCreation = v; }
}
