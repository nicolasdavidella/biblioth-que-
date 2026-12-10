package com.exemple.bibliotheque.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Données saisies dans le formulaire d'emprunt. */
public class EmpruntForm {

    @NotNull(message = "Choisissez un livre.")
    private Long livreId;

    @NotNull(message = "Choisissez un membre.")
    private Long membreId;

    @NotNull(message = "La durée est obligatoire.")
    @Min(value = 1, message = "La durée minimale est de 1 jour.")
    @Max(value = 60, message = "La durée maximale est de 60 jours.")
    private Integer dureeJours = 14;

    public Long getLivreId() { return livreId; }
    public void setLivreId(Long livreId) { this.livreId = livreId; }

    public Long getMembreId() { return membreId; }
    public void setMembreId(Long membreId) { this.membreId = membreId; }

    public Integer getDureeJours() { return dureeJours; }
    public void setDureeJours(Integer dureeJours) { this.dureeJours = dureeJours; }
}
