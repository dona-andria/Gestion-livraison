package com.sio2.livraison.controller;

import com.sio2.livraison.dto.InscriptionRequest;
import com.sio2.livraison.dto.LoginReponse;
import com.sio2.livraison.dto.LoginRequest;
import com.sio2.livraison.dto.UtilisateurVue;
import com.sio2.livraison.security.Securite;
import com.sio2.livraison.security.TokenService;
import com.sio2.livraison.security.UtilisateurConnecte;
import com.sio2.livraison.service.AuthService;
import com.sio2.livraison.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AuthService authService;
    private final UtilisateurService utilisateurService;
    private final TokenService tokens;

    public AuthRestController(AuthService authService, UtilisateurService utilisateurService, TokenService tokens) {
        this.authService = authService;
        this.utilisateurService = utilisateurService;
        this.tokens = tokens;
    }

    @PostMapping("/login")
    public LoginReponse login(@Valid @RequestBody LoginRequest r) {
        return authService.connecter(r);
    }

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurVue inscription(@Valid @RequestBody InscriptionRequest r) {
        return UtilisateurVue.de(utilisateurService.inscrire(r));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader(value = "Authorization", required = false) String entete) {
        if (entete != null && entete.startsWith("Bearer ")) {
            tokens.revoquer(entete.substring(7).trim());
        }
    }

    @GetMapping("/moi")
    public UtilisateurConnecte moi() {
        return Securite.courant();
    }
}
