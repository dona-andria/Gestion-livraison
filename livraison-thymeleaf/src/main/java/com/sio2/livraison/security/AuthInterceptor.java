package com.sio2.livraison.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Exige une connexion pour toutes les pages (sauf connexion, inscription, CSS) et applique
 * les droits par rôle. L'API refait ces contrôles de son côté : ici on évite surtout d'afficher
 * des pages inutiles à l'utilisateur.
 */
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String contexte = request.getContextPath();
        String chemin = request.getRequestURI().substring(contexte.length());

        HttpSession session = request.getSession(false);
        Object o = session == null ? null : session.getAttribute(SessionUser.CLE);
        if (!(o instanceof SessionUser user)) {
            response.sendRedirect(contexte + "/login");
            return false;
        }
        if (!autorise(chemin, user)) {
            response.sendRedirect(contexte + "/acces-refuse");
            return false;
        }
        return true;
    }

    private boolean autorise(String chemin, SessionUser u) {
        if (chemin.startsWith("/utilisateurs")) {
            return u.isAdmin();
        }
        if (chemin.startsWith("/livreurs")) {
            return u.isStaff();
        }
        if (chemin.startsWith("/commandes")) {
            if (chemin.equals("/commandes/nouveau") || chemin.equals("/commandes/enregistrer") || chemin.endsWith("/modifier")) {
                return !u.isLivreur();
            }
            if (chemin.endsWith("/supprimer")) {
                return u.isAdmin();
            }
            if (chemin.endsWith("/assigner")) {
                return u.isStaff();
            }
        }
        return true;
    }
}
