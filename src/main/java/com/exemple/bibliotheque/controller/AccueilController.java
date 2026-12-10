package com.exemple.bibliotheque.controller;

import com.exemple.bibliotheque.service.EmpruntService;
import com.exemple.bibliotheque.service.StatistiquesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccueilController {

    private final StatistiquesService statistiquesService;
    private final EmpruntService empruntService;

    public AccueilController(StatistiquesService statistiquesService, EmpruntService empruntService) {
        this.statistiquesService = statistiquesService;
        this.empruntService = empruntService;
    }

    @GetMapping("/")
    public String accueil(Model model) {
        model.addAttribute("stats", statistiquesService.calculer());
        model.addAttribute("retards", empruntService.enRetard());
        return "index";
    }
}
