package com.sio2.livraison.controller;

import com.sio2.livraison.dto.DashboardVue;
import com.sio2.livraison.security.Securite;
import com.sio2.livraison.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardRestController {

    private final DashboardService service;

    public DashboardRestController(DashboardService service) {
        this.service = service;
    }

    @GetMapping
    public DashboardVue dashboard() {
        return service.pour(Securite.courant());
    }
}
