package com.sio2.livraison.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginReponse {
    private String token;
    private Long id, livreurId;
    private String nomComplet, email, role;

    public LoginReponse() {}
    public String getToken() { return token; } public void setToken(String v) { token = v; }
    public Long getId() { return id; } public void setId(Long v) { id = v; }
    public Long getLivreurId() { return livreurId; } public void setLivreurId(Long v) { livreurId = v; }
    public String getNomComplet() { return nomComplet; } public void setNomComplet(String v) { nomComplet = v; }
    public String getEmail() { return email; } public void setEmail(String v) { email = v; }
    public String getRole() { return role; } public void setRole(String v) { role = v; }
}
