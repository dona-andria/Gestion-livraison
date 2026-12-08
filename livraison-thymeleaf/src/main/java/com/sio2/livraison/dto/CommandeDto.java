package com.sio2.livraison.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommandeDto {
 private Long id, clientId, livreurId;
 private String livreurNom, livreurTelephone, nomClient, adressePickup, adresseLivraison, tailleColis, typeColis, statut, priorite, notes;
 private Double poidsColis, distanceKm, coutLivraison;
 private LocalDateTime dateSouhaitee, dateCreation, dateAssignation, dateDebut, dateLivraison, dateAnnulation;
 public CommandeDto(){}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getClientId(){return clientId;} public void setClientId(Long v){clientId=v;}
 public Long getLivreurId(){return livreurId;} public void setLivreurId(Long v){livreurId=v;}
 public String getNomClient(){return nomClient;} public void setNomClient(String v){nomClient=v;}
 public String getAdressePickup(){return adressePickup;} public void setAdressePickup(String v){adressePickup=v;}
 public String getAdresseLivraison(){return adresseLivraison;} public void setAdresseLivraison(String v){adresseLivraison=v;}
 public String getTailleColis(){return tailleColis;} public void setTailleColis(String v){tailleColis=v;}
 public String getTypeColis(){return typeColis;} public void setTypeColis(String v){typeColis=v;}
 public String getStatut(){return statut;} public void setStatut(String v){statut=v;}
 public String getPriorite(){return priorite;} public void setPriorite(String v){priorite=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
 public Double getPoidsColis(){return poidsColis;} public void setPoidsColis(Double v){poidsColis=v;}
 public Double getDistanceKm(){return distanceKm;} public void setDistanceKm(Double v){distanceKm=v;}
 public Double getCoutLivraison(){return coutLivraison;} public void setCoutLivraison(Double v){coutLivraison=v;}
 public LocalDateTime getDateSouhaitee(){return dateSouhaitee;} public void setDateSouhaitee(LocalDateTime v){dateSouhaitee=v;}
 public LocalDateTime getDateCreation(){return dateCreation;} public void setDateCreation(LocalDateTime v){dateCreation=v;}
 public LocalDateTime getDateAssignation(){return dateAssignation;} public void setDateAssignation(LocalDateTime v){dateAssignation=v;}
 public LocalDateTime getDateDebut(){return dateDebut;} public void setDateDebut(LocalDateTime v){dateDebut=v;}
 public LocalDateTime getDateLivraison(){return dateLivraison;} public void setDateLivraison(LocalDateTime v){dateLivraison=v;}
 public LocalDateTime getDateAnnulation(){return dateAnnulation;} public void setDateAnnulation(LocalDateTime v){dateAnnulation=v;}
 public String getLivreurNom(){return livreurNom;} public void setLivreurNom(String v){livreurNom=v;}
 public String getLivreurTelephone(){return livreurTelephone;} public void setLivreurTelephone(String v){livreurTelephone=v;}
}
