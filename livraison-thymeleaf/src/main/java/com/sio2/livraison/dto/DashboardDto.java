package com.sio2.livraison.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DashboardDto {
    private Long nbCommandes;
    private Long nbAttente;
    private Long nbAssignees;
    private Long nbEnCours;
    private Long nbLivrees;
    private Long nbLivreurs;
    private Long nbUtilisateurs;

    public DashboardDto() {}

    public Long getNbCommandes() { return nbCommandes; } public void setNbCommandes(Long v) { this.nbCommandes = v; }
    public Long getNbAttente() { return nbAttente; } public void setNbAttente(Long v) { this.nbAttente = v; }
    public Long getNbAssignees() { return nbAssignees; } public void setNbAssignees(Long v) { this.nbAssignees = v; }
    public Long getNbEnCours() { return nbEnCours; } public void setNbEnCours(Long v) { this.nbEnCours = v; }
    public Long getNbLivrees() { return nbLivrees; } public void setNbLivrees(Long v) { this.nbLivrees = v; }
    public Long getNbLivreurs() { return nbLivreurs; } public void setNbLivreurs(Long v) { this.nbLivreurs = v; }
    public Long getNbUtilisateurs() { return nbUtilisateurs; } public void setNbUtilisateurs(Long v) { this.nbUtilisateurs = v; }
}
