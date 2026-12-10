package com.exemple.bibliotheque.service;

import com.exemple.bibliotheque.exception.BusinessException;
import com.exemple.bibliotheque.exception.RessourceIntrouvableException;
import com.exemple.bibliotheque.model.Membre;
import com.exemple.bibliotheque.repository.EmpruntRepository;
import com.exemple.bibliotheque.repository.MembreRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MembreService {

    private final MembreRepository membreRepository;
    private final EmpruntRepository empruntRepository;

    public MembreService(MembreRepository membreRepository, EmpruntRepository empruntRepository) {
        this.membreRepository = membreRepository;
        this.empruntRepository = empruntRepository;
    }

    public List<Membre> lister() {
        return membreRepository.findAll(Sort.by("nom"));
    }

    public Membre trouver(Long id) {
        return membreRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Ce membre n'existe pas."));
    }

    /** Vrai si l'e-mail appartient déjà à un autre membre que celui d'identifiant {@code idExclu}. */
    public boolean emailUtilise(String email, Long idExclu) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return membreRepository.findByEmailIgnoreCase(email.trim())
                .filter(m -> idExclu == null || !m.getId().equals(idExclu))
                .isPresent();
    }

    @Transactional
    public Membre creer(Membre membre) {
        membre.setId(null);
        membre.setEmail(membre.getEmail().trim());
        membre.setDateInscription(LocalDate.now());
        return membreRepository.save(membre);
    }

    @Transactional
    public Membre modifier(Long id, Membre donnees) {
        Membre membre = trouver(id);
        membre.setNom(donnees.getNom());
        membre.setEmail(donnees.getEmail().trim());
        return membre;
    }

    @Transactional
    public void supprimer(Long id) {
        Membre membre = trouver(id);
        if (empruntRepository.existsByMembreId(id)) {
            throw new BusinessException("Impossible de supprimer " + membre.getNom()
                    + " : ce membre a un historique d'emprunts.");
        }
        membreRepository.delete(membre);
    }
}
