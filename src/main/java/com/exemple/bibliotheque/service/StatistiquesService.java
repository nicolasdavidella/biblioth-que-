package com.exemple.bibliotheque.service;

import com.exemple.bibliotheque.repository.EmpruntRepository;
import com.exemple.bibliotheque.repository.LivreRepository;
import com.exemple.bibliotheque.repository.MembreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class StatistiquesService {

    /** Chiffres affichés sur la page d'accueil. */
    public record Statistiques(long livres, long disponibles, long membres, long empruntsEnCours, long enRetard) {
    }

    private final LivreRepository livreRepository;
    private final MembreRepository membreRepository;
    private final EmpruntRepository empruntRepository;

    public StatistiquesService(LivreRepository livreRepository,
                               MembreRepository membreRepository,
                               EmpruntRepository empruntRepository) {
        this.livreRepository = livreRepository;
        this.membreRepository = membreRepository;
        this.empruntRepository = empruntRepository;
    }

    public Statistiques calculer() {
        return new Statistiques(
                livreRepository.count(),
                livreRepository.countByDisponibleTrue(),
                membreRepository.count(),
                empruntRepository.countByDateRetourEffectiveIsNull(),
                empruntRepository.countByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(LocalDate.now()));
    }
}
