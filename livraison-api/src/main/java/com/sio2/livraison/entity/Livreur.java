package com.sio2.livraison.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "livreur")
public class Livreur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_id", nullable = false, unique = true)
    private Long utilisateurId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutLivreur statut = StatutLivreur.DISPONIBLE;

    @Column(name = "nb_livraisons", nullable = false)
    private int nbLivraisons = 0;

    @Column(name = "note_moyenne")
    private Double noteMoyenne = 0.0;

    private Double latitude;

    private Double longitude;

    @Column(name = "date_inscription")
    private LocalDateTime dateInscription = LocalDateTime.now();

    public Livreur() {}

    public Long getId() { return id; } public void setId(Long v) { id = v; }
    public Long getUtilisateurId() { return utilisateurId; } public void setUtilisateurId(Long v) { utilisateurId = v; }
    public StatutLivreur getStatut() { return statut; } public void setStatut(StatutLivreur v) { statut = v; }
    public int getNbLivraisons() { return nbLivraisons; } public void setNbLivraisons(int v) { nbLivraisons = v; }
    public Double getNoteMoyenne() { return noteMoyenne; } public void setNoteMoyenne(Double v) { noteMoyenne = v; }
    public Double getLatitude() { return latitude; } public void setLatitude(Double v) { latitude = v; }
    public Double getLongitude() { return longitude; } public void setLongitude(Double v) { longitude = v; }
    public LocalDateTime getDateInscription() { return dateInscription; } public void setDateInscription(LocalDateTime v) { dateInscription = v; }
}
