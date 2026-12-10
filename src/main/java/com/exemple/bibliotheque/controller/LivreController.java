package com.exemple.bibliotheque.controller;

import com.exemple.bibliotheque.exception.BusinessException;
import com.exemple.bibliotheque.model.Livre;
import com.exemple.bibliotheque.service.LivreService;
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
@RequestMapping("/livres")
public class LivreController {

    private final LivreService livreService;

    public LivreController(LivreService livreService) {
        this.livreService = livreService;
    }

    @GetMapping
    public String liste(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("livres", livreService.rechercher(q));
        model.addAttribute("q", q);
        return "livres/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("livre", new Livre());
        preparerFormulaire(model, "Ajouter un livre", "/livres");
        return "livres/formulaire";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("livre") Livre livre, BindingResult result,
                        Model model, RedirectAttributes redirect) {
        if (livreService.isbnUtilise(livre.getIsbn(), null)) {
            result.rejectValue("isbn", "isbn.utilise", "Cet ISBN existe déjà.");
        }
        if (result.hasErrors()) {
            preparerFormulaire(model, "Ajouter un livre", "/livres");
            return "livres/formulaire";
        }
        Livre cree = livreService.creer(livre);
        redirect.addFlashAttribute("succes", "« " + cree.getTitre() + " » a été ajouté.");
        return "redirect:/livres";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("livre", livreService.trouver(id));
        preparerFormulaire(model, "Modifier le livre", "/livres/" + id);
        return "livres/formulaire";
    }

    @PostMapping("/{id}")
    public String mettreAJour(@PathVariable Long id, @Valid @ModelAttribute("livre") Livre livre,
                              BindingResult result, Model model, RedirectAttributes redirect) {
        if (livreService.isbnUtilise(livre.getIsbn(), id)) {
            result.rejectValue("isbn", "isbn.utilise", "Cet ISBN existe déjà.");
        }
        if (result.hasErrors()) {
            preparerFormulaire(model, "Modifier le livre", "/livres/" + id);
            return "livres/formulaire";
        }
        Livre modifie = livreService.modifier(id, livre);
        redirect.addFlashAttribute("succes", "« " + modifie.getTitre() + " » a été modifié.");
        return "redirect:/livres";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            livreService.supprimer(id);
            redirect.addFlashAttribute("succes", "Le livre a été supprimé.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/livres";
    }

    private void preparerFormulaire(Model model, String titrePage, String action) {
        model.addAttribute("titrePage", titrePage);
        model.addAttribute("action", action);
    }
}
