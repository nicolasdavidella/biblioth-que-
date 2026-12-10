package com.exemple.bibliotheque.service;

import com.exemple.bibliotheque.exception.BusinessException;
import com.exemple.bibliotheque.exception.RessourceIntrouvableException;
import com.exemple.bibliotheque.model.Livre;
import com.exemple.bibliotheque.repository.EmpruntRepository;
import com.exemple.bibliotheque.repository.LivreRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class LivreService {

    private final LivreRepository livreRepository;
    private final EmpruntRepository empruntRepository;

    public LivreService(LivreRepository livreRepository, EmpruntRepository empruntRepository) {
        this.livreRepository = livreRepository;
        this.empruntRepository = empruntRepository;
    }

    public List<Livre> rechercher(String q) {
        if (q == null || q.isBlank()) {
            return livreRepository.findAll(Sort.by("titre"));
        }
        return livreRepository.rechercher(q.trim());
    }

    public List<Livre> disponibles() {
        return livreRepository.findByDisponibleTrueOrderByTitreAsc();
    }

    public Livre trouver(Long id) {
        return livreRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Ce livre n'existe pas."));
    }

    /** Vrai si l'ISBN appartient déjà à un autre livre que celui d'identifiant {@code idExclu}. */
    public boolean isbnUtilise(String isbn, Long idExclu) {
        if (isbn == null || isbn.isBlank()) {
            return false;
        }
        return livreRepository.findByIsbn(isbn.trim())
                .filter(l -> idExclu == null || !l.getId().equals(idExclu))
                .isPresent();
    }

    @Transactional
    public Livre creer(Livre livre) {
        livre.setId(null);
        livre.setDisponible(true);
        livre.setIsbn(livre.getIsbn().trim());
        return livreRepository.save(livre);
    }

    @Transactional
    public Livre modifier(Long id, Livre donnees) {
        Livre livre = trouver(id);
        livre.setTitre(donnees.getTitre());
        livre.setAuteur(donnees.getAuteur());
        livre.setIsbn(donnees.getIsbn().trim());
        livre.setAnneePublication(donnees.getAnneePublication());
        return livre;
    }

    @Transactional
    public void supprimer(Long id) {
        Livre livre = trouver(id);
        if (empruntRepository.existsByLivreId(id)) {
            throw new BusinessException("Impossible de supprimer « " + livre.getTitre()
                    + " » : ce livre a un historique d'emprunts.");
        }
        livreRepository.delete(livre);
    }
}
