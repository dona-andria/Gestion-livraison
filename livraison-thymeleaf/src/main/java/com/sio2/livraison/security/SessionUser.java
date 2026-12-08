package com.sio2.livraison.security;

import java.io.Serializable;

/** Utilisateur connecté, conservé dans la session HTTP de l'interface. */
public class SessionUser implements Serializable {

    public static final String CLE = "utilisateurConnecte";

    private final Long id;
    private final String nomComplet;
    private final String email;
    private final String role;
    private final Long livreurId;
    private final String token;

    public SessionUser(Long id, String nomComplet, String email, String role, Long livreurId, String token) {
        this.id = id;
        this.nomComplet = nomComplet;
        this.email = email;
        this.role = role;
        this.livreurId = livreurId;
        this.token = token;
    }

    public Long getId() { return id; }
    public String getNomComplet() { return nomComplet; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public Long getLivreurId() { return livreurId; }
    public String getToken() { return token; }

    public boolean isAdmin() { return "ADMIN".equals(role); }
    public boolean isDispatcher() { return "DISPATCHER".equals(role); }
    public boolean isStaff() { return isAdmin() || isDispatcher(); }
    public boolean isClient() { return "CLIENT".equals(role); }
    public boolean isLivreur() { return "LIVREUR".equals(role); }
}
