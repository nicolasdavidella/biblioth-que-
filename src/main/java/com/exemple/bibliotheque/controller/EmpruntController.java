package com.exemple.bibliotheque.controller;

import com.exemple.bibliotheque.dto.EmpruntForm;
import com.exemple.bibliotheque.exception.BusinessException;
import com.exemple.bibliotheque.model.Emprunt;
import com.exemple.bibliotheque.service.EmpruntService;
import com.exemple.bibliotheque.service.LivreService;
import com.exemple.bibliotheque.service.MembreService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/emprunts")
public class EmpruntController {

    private final EmpruntService empruntService;
    private final LivreService livreService;
    private final MembreService membreService;

    public EmpruntController(EmpruntService empruntService, LivreService livreService, MembreService membreService) {
        this.empruntService = empruntService;
        this.livreService = livreService;
        this.membreService = membreService;
    }

    @GetMapping
    public String enCours(Model model) {
        model.addAttribute("emprunts", empruntService.enCours());
        model.addAttribute("titrePage", "Emprunts en cours");
        model.addAttribute("historique", false);
        return "emprunts/liste";
    }

    @GetMapping("/historique")
    public String historique(Model model) {
        model.addAttribute("emprunts", empruntService.historique());
        model.addAttribute("titrePage", "Historique des emprunts");
        model.addAttribute("historique", true);
        return "emprunts/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(@RequestParam(required = false) Long livreId, Model model) {
        EmpruntForm form = new EmpruntForm();
        form.setLivreId(livreId);
        model.addAttribute("empruntForm", form);
        preparerFormulaire(model);
        return "emprunts/formulaire";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("empruntForm") EmpruntForm form, BindingResult result,
                        Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                Emprunt emprunt = empruntService.emprunter(form.getLivreId(), form.getMembreId(), form.getDureeJours());
                redirect.addFlashAttribute("succes", "« " + emprunt.getLivre().getTitre()
                        + " » est emprunté par " + emprunt.getMembre().getNom() + ".");
                return "redirect:/emprunts";
            } catch (BusinessException e) {
                result.reject("emprunt.refuse", e.getMessage());
            }
        }
        preparerFormulaire(model);
        return "emprunts/formulaire";
    }

    @PostMapping("/{id}/retour")
    public String retourner(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            Emprunt emprunt = empruntService.retourner(id);
            redirect.addFlashAttribute("succes", "« " + emprunt.getLivre().getTitre() + " » a été rendu.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/emprunts";
    }

    private void preparerFormulaire(Model model) {
        model.addAttribute("livres", livreService.disponibles());
        model.addAttribute("membres", membreService.lister());
    }
}
