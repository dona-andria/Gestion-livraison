package com.sio2.livraison.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "commande")
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(name = "livreur_id")
    private Long livreurId;

    @Column(name = "nom_client", nullable = false, length = 150)
    private String nomClient;

    @Column(name = "adresse_pickup", nullable = false)
    private String adressePickup;

    @Column(name = "adresse_livraison", nullable = false)
    private String adresseLivraison;

    @Column(name = "poids_colis")
    private Double poidsColis;

    @Enumerated(EnumType.STRING)
    @Column(name = "taille_colis")
    private TailleColis tailleColis = TailleColis.PETIT;

    @Column(name = "type_colis", length = 100)
    private String typeColis;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCommande statut = StatutCommande.EN_ATTENTE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priorite priorite = Priorite.NORMALE;

    @Column(name = "date_souhaitee")
    private LocalDateTime dateSouhaitee;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Column(name = "date_assignation")
    private LocalDateTime dateAssignation;

    @Column(name = "date_debut")
    private LocalDateTime dateDebut;

    @Column(name = "date_livraison")
    private LocalDateTime dateLivraison;

    @Column(name = "date_annulation")
    private LocalDateTime dateAnnulation;

    @Column(name = "distance_km")
    private Double distanceKm = 0.0;

    @Column(name = "cout_livraison")
    private Double coutLivraison = 1000.0;

    @Column(columnDefinition = "TEXT")
    private String notes;

    public Commande() {}

    public Long getId() { return id; } public void setId(Long v) { id = v; }
    public Long getClientId() { return clientId; } public void setClientId(Long v) { clientId = v; }
    public Long getLivreurId() { return livreurId; } public void setLivreurId(Long v) { livreurId = v; }
    public String getNomClient() { return nomClient; } public void setNomClient(String v) { nomClient = v; }
    public String getAdressePickup() { return adressePickup; } public void setAdressePickup(String v) { adressePickup = v; }
    public String getAdresseLivraison() { return adresseLivraison; } public void setAdresseLivraison(String v) { adresseLivraison = v; }
    public Double getPoidsColis() { return poidsColis; } public void setPoidsColis(Double v) { poidsColis = v; }
    public TailleColis getTailleColis() { return tailleColis; } public void setTailleColis(TailleColis v) { tailleColis = v; }
    public String getTypeColis() { return typeColis; } public void setTypeColis(String v) { typeColis = v; }
    public StatutCommande getStatut() { return statut; } public void setStatut(StatutCommande v) { statut = v; }
    public Priorite getPriorite() { return priorite; } public void setPriorite(Priorite v) { priorite = v; }
    public LocalDateTime getDateSouhaitee() { return dateSouhaitee; } public void setDateSouhaitee(LocalDateTime v) { dateSouhaitee = v; }
    public LocalDateTime getDateCreation() { return dateCreation; } public void setDateCreation(LocalDateTime v) { dateCreation = v; }
    public LocalDateTime getDateAssignation() { return dateAssignation; } public void setDateAssignation(LocalDateTime v) { dateAssignation = v; }
    public LocalDateTime getDateDebut() { return dateDebut; } public void setDateDebut(LocalDateTime v) { dateDebut = v; }
    public LocalDateTime getDateLivraison() { return dateLivraison; } public void setDateLivraison(LocalDateTime v) { dateLivraison = v; }
    public LocalDateTime getDateAnnulation() { return dateAnnulation; } public void setDateAnnulation(LocalDateTime v) { dateAnnulation = v; }
    public Double getDistanceKm() { return distanceKm; } public void setDistanceKm(Double v) { distanceKm = v; }
    public Double getCoutLivraison() { return coutLivraison; } public void setCoutLivraison(Double v) { coutLivraison = v; }
    public String getNotes() { return notes; } public void setNotes(String v) { notes = v; }
}
