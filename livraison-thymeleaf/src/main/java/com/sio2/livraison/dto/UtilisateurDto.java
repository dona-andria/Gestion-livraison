package com.sio2.livraison.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UtilisateurDto {
    private Long id;
    private String nom, prenom, email, role, telephone, nomComplet;
    private Boolean actif = true;
    private LocalDateTime dateCreation;

    public UtilisateurDto() {}
    public Long getId() { return id; } public void setId(Long v) { id = v; }
    public String getNom() { return nom; } public void setNom(String v) { nom = v; }
    public String getPrenom() { return prenom; } public void setPrenom(String v) { prenom = v; }
    public String getEmail() { return email; } public void setEmail(String v) { email = v; }
    public String getRole() { return role; } public void setRole(String v) { role = v; }
    public String getTelephone() { return telephone; } public void setTelephone(String v) { telephone = v; }
    public String getNomComplet() { return nomComplet; } public void setNomComplet(String v) { nomComplet = v; }
    public Boolean getActif() { return actif; } public void setActif(Boolean v) { actif = v; }
    public LocalDateTime getDateCreation() { return dateCreation; } public void setDateCreation(LocalDateTime v) { dateCreation = v; }
}
