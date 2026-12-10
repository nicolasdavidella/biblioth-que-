package com.exemple.bibliotheque.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire.")
    @Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères.")
    private String titre;

    @NotBlank(message = "L'auteur est obligatoire.")
    @Size(max = 150, message = "Le nom de l'auteur ne doit pas dépasser 150 caractères.")
    private String auteur;

    @NotBlank(message = "L'ISBN est obligatoire.")
    @Size(max = 20, message = "L'ISBN ne doit pas dépasser 20 caractères.")
    @Column(unique = true)
    private String isbn;

    @NotNull(message = "L'année de publication est obligatoire.")
    @Min(value = 1000, message = "L'année doit être supérieure ou égale à 1000.")
    @Max(value = 2100, message = "L'année doit être inférieure ou égale à 2100.")
    private Integer anneePublication;

    private boolean disponible = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public Integer getAnneePublication() { return anneePublication; }
    public void setAnneePublication(Integer anneePublication) { this.anneePublication = anneePublication; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}
