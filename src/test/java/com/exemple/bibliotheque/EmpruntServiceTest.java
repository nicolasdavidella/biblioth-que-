package com.exemple.bibliotheque;

import com.exemple.bibliotheque.exception.BusinessException;
import com.exemple.bibliotheque.model.Emprunt;
import com.exemple.bibliotheque.model.Livre;
import com.exemple.bibliotheque.model.Membre;
import com.exemple.bibliotheque.repository.LivreRepository;
import com.exemple.bibliotheque.repository.MembreRepository;
import com.exemple.bibliotheque.service.EmpruntService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class EmpruntServiceTest {

    @Autowired
    private EmpruntService empruntService;
    @Autowired
    private LivreRepository livreRepository;
    @Autowired
    private MembreRepository membreRepository;

    private Livre livre;
    private Membre membre;

    @BeforeEach
    void preparer() {
        String suffixe = UUID.randomUUID().toString();

        Livre l = new Livre();
        l.setTitre("Livre de test");
        l.setAuteur("Auteur de test");
        l.setIsbn("TEST-" + suffixe.substring(0,15));
        l.setAnneePublication(2020);
        livre = livreRepository.save(l);

        Membre m = new Membre();
        m.setNom("Membre de test");
        m.setEmail(suffixe + "@test.cm");
        membre = membreRepository.save(m);
    }

    @Test
    void emprunterRendLeLivreIndisponible() {
        Emprunt emprunt = empruntService.emprunter(livre.getId(), membre.getId(), 14);

        assertFalse(livre.isDisponible());
        assertEquals(LocalDate.now().plusDays(14), emprunt.getDateRetourPrevue());
        assertEquals("En cours", emprunt.getStatut());
    }

    @Test
    void emprunterUnLivreDejaEmprunteEstRefuse() {
        empruntService.emprunter(livre.getId(), membre.getId(), 14);

        assertThrows(BusinessException.class,
                () -> empruntService.emprunter(livre.getId(), membre.getId(), 14));
    }

    @Test
    void retournerRendLeLivreDisponible() {
        Emprunt emprunt = empruntService.emprunter(livre.getId(), membre.getId(), 14);

        empruntService.retourner(emprunt.getId());

        assertTrue(livre.isDisponible());
        assertEquals("Rendu", emprunt.getStatut());
        assertThrows(BusinessException.class, () -> empruntService.retourner(emprunt.getId()));
    }
}
