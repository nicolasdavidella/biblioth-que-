package com.exemple.bibliotheque.controller;

import com.exemple.bibliotheque.exception.BusinessException;
import com.exemple.bibliotheque.model.Membre;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/membres")
public class MembreController {

    private final MembreService membreService;

    public MembreController(MembreService membreService) {
        this.membreService = membreService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("membres", membreService.lister());
        return "membres/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("membre", new Membre());
        preparerFormulaire(model, "Inscrire un membre", "/membres");
        return "membres/formulaire";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("membre") Membre membre, BindingResult result,
                        Model model, RedirectAttributes redirect) {
        if (membreService.emailUtilise(membre.getEmail(), null)) {
            result.rejectValue("email", "email.utilise", "Cette adresse e-mail est déjà utilisée.");
        }
        if (result.hasErrors()) {
            preparerFormulaire(model, "Inscrire un membre", "/membres");
            return "membres/formulaire";
        }
        Membre cree = membreService.creer(membre);
        redirect.addFlashAttribute("succes", cree.getNom() + " a été inscrit(e).");
        return "redirect:/membres";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("membre", membreService.trouver(id));
        preparerFormulaire(model, "Modifier le membre", "/membres/" + id);
        return "membres/formulaire";
    }

    @PostMapping("/{id}")
    public String mettreAJour(@PathVariable Long id, @Valid @ModelAttribute("membre") Membre membre,
                              BindingResult result, Model model, RedirectAttributes redirect) {
        if (membreService.emailUtilise(membre.getEmail(), id)) {
            result.rejectValue("email", "email.utilise", "Cette adresse e-mail est déjà utilisée.");
        }
        if (result.hasErrors()) {
            preparerFormulaire(model, "Modifier le membre", "/membres/" + id);
            return "membres/formulaire";
        }
        Membre modifie = membreService.modifier(id, membre);
        redirect.addFlashAttribute("succes", "Les informations de " + modifie.getNom() + " ont été modifiées.");
        return "redirect:/membres";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            membreService.supprimer(id);
            redirect.addFlashAttribute("succes", "Le membre a été supprimé.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/membres";
    }

    private void preparerFormulaire(Model model, String titrePage, String action) {
        model.addAttribute("titrePage", titrePage);
        model.addAttribute("action", action);
    }
}
