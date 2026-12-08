package com.sio2.livraison.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LivreurDto {
    private Long id, utilisateurId;
    private String nomComplet, email, telephone, statut;
    private int nbLivraisons;
    private Double noteMoyenne, latitude, longitude;
    private LocalDateTime dateInscription;

    public LivreurDto() {}
    public Long getId() { return id; } public void setId(Long v) { id = v; }
    public Long getUtilisateurId() { return utilisateurId; } public void setUtilisateurId(Long v) { utilisateurId = v; }
    public String getNomComplet() { return nomComplet; } public void setNomComplet(String v) { nomComplet = v; }
    public String getEmail() { return email; } public void setEmail(String v) { email = v; }
    public String getTelephone() { return telephone; } public void setTelephone(String v) { telephone = v; }
    public String getStatut() { return statut; } public void setStatut(String v) { statut = v; }
    public int getNbLivraisons() { return nbLivraisons; } public void setNbLivraisons(int v) { nbLivraisons = v; }
    public Double getNoteMoyenne() { return noteMoyenne; } public void setNoteMoyenne(Double v) { noteMoyenne = v; }
    public Double getLatitude() { return latitude; } public void setLatitude(Double v) { latitude = v; }
    public Double getLongitude() { return longitude; } public void setLongitude(Double v) { longitude = v; }
    public LocalDateTime getDateInscription() { return dateInscription; } public void setDateInscription(LocalDateTime v) { dateInscription = v; }
}
