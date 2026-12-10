package com.exemple.bibliotheque.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;

@Entity
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "livre_id")
    private Livre livre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "membre_id")
    private Membre membre;

    private LocalDate dateEmprunt;

    private LocalDate dateRetourPrevue;

    private LocalDate dateRetourEffective;

    protected Emprunt() {
        // requis par JPA
    }

    public Emprunt(Livre livre, Membre membre, LocalDate dateEmprunt, LocalDate dateRetourPrevue) {
        this.livre = livre;
        this.membre = membre;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
    }

    public boolean isRendu() {
        return dateRetourEffective != null;
    }

    public boolean isEnRetard() {
        return !isRendu() && dateRetourPrevue.isBefore(LocalDate.now());
    }

    public String getStatut() {
        if (isRendu()) {
            return "Rendu";
        }
        return isEnRetard() ? "En retard" : "En cours";
    }

    public Long getId() { return id; }

    public Livre getLivre() { return livre; }

    public Membre getMembre() { return membre; }

    public LocalDate getDateEmprunt() { return dateEmprunt; }

    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }

    public LocalDate getDateRetourEffective() { return dateRetourEffective; }
    public void setDateRetourEffective(LocalDate dateRetourEffective) { this.dateRetourEffective = dateRetourEffective; }
}
