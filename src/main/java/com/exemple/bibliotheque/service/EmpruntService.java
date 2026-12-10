package com.exemple.bibliotheque.service;

import com.exemple.bibliotheque.exception.BusinessException;
import com.exemple.bibliotheque.exception.RessourceIntrouvableException;
import com.exemple.bibliotheque.model.Emprunt;
import com.exemple.bibliotheque.model.Livre;
import com.exemple.bibliotheque.model.Membre;
import com.exemple.bibliotheque.repository.EmpruntRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EmpruntService {

    /** Nombre maximal d'emprunts simultanés par membre. */
    public static final int MAX_EMPRUNTS_PAR_MEMBRE = 3;

    private final EmpruntRepository empruntRepository;
    private final LivreService livreService;
    private final MembreService membreService;

    public EmpruntService(EmpruntRepository empruntRepository,
                          LivreService livreService,
                          MembreService membreService) {
        this.empruntRepository = empruntRepository;
        this.livreService = livreService;
        this.membreService = membreService;
    }

    public List<Emprunt> enCours() {
        return empruntRepository.findByDateRetourEffectiveIsNullOrderByDateRetourPrevueAsc();
    }

    public List<Emprunt> enRetard() {
        return empruntRepository
                .findByDateRetourEffectiveIsNullAndDateRetourPrevueBeforeOrderByDateRetourPrevueAsc(LocalDate.now());
    }

    public List<Emprunt> historique() {
        return empruntRepository.findAllByOrderByDateEmpruntDescIdDesc();
    }

    @Transactional
    public Emprunt emprunter(Long livreId, Long membreId, int dureeJours) {
        Livre livre = livreService.trouver(livreId);
        Membre membre = membreService.trouver(membreId);

        if (!livre.isDisponible()) {
            throw new BusinessException("« " + livre.getTitre() + " » est déjà emprunté.");
        }
        long enCours = empruntRepository.countByMembreIdAndDateRetourEffectiveIsNull(membreId);
        if (enCours >= MAX_EMPRUNTS_PAR_MEMBRE) {
            throw new BusinessException(membre.getNom() + " a déjà " + MAX_EMPRUNTS_PAR_MEMBRE
                    + " emprunts en cours : un livre doit être rendu avant d'en emprunter un autre.");
        }

        LocalDate aujourdhui = LocalDate.now();
        livre.setDisponible(false);
        return empruntRepository.save(new Emprunt(livre, membre, aujourdhui, aujourdhui.plusDays(dureeJours)));
    }

    @Transactional
    public Emprunt retourner(Long empruntId) {
        Emprunt emprunt = empruntRepository.findById(empruntId)
                .orElseThrow(() -> new RessourceIntrouvableException("Cet emprunt n'existe pas."));
        if (emprunt.isRendu()) {
            throw new BusinessException("Ce livre a déjà été rendu.");
        }
        emprunt.setDateRetourEffective(LocalDate.now());
        emprunt.getLivre().setDisponible(true);
        return emprunt;
    }
}
