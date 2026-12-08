package com.sio2.livraison.controller;

import com.sio2.livraison.dto.DashboardDto;
import com.sio2.livraison.security.SessionUser;
import com.sio2.livraison.web.ApiController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.client.RestClient;

@Controller
public class DashboardController extends ApiController {

    public DashboardController(RestClient livraisonRestClient) {
        super(livraisonRestClient);
    }

    @GetMapping("/")
    public String racine() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(@SessionAttribute(SessionUser.CLE) SessionUser user, Model model) {
        model.addAttribute("stats", api.get().uri("/api/dashboard").retrieve().body(DashboardDto.class));

        if (user.isAdmin()) {
            return "dashboard/admin";
        }
        if (user.isDispatcher()) {
            return "dashboard/dispatcher";
        }
        if (user.isLivreur()) {
            return "dashboard/livreur";
        }
        return "dashboard/client";
    }
}
