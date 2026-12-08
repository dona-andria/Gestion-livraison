package com.sio2.livraison.exception;

public class IdentifiantsInvalidesException extends RuntimeException {
    public IdentifiantsInvalidesException() {
        super("Adresse e-mail ou mot de passe incorrect.");
    }
}
