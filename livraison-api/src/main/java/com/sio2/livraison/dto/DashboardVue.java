package com.sio2.livraison.dto;

/** Chiffres du tableau de bord : les champs non concernés par le rôle valent null. */
public record DashboardVue(Long nbCommandes, Long nbAttente, Long nbAssignees, Long nbEnCours,
                           Long nbLivrees, Long nbLivreurs, Long nbUtilisateurs) {}
