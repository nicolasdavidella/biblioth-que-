package com.exemple.bibliotheque;

import com.exemple.bibliotheque.model.Emprunt;
import com.exemple.bibliotheque.model.Livre;
import com.exemple.bibliotheque.model.Membre;
import com.exemple.bibliotheque.repository.EmpruntRepository;
import com.exemple.bibliotheque.repository.LivreRepository;
import com.exemple.bibliotheque.repository.MembreRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** Charge quelques données d'exemple au démarrage, la base H2 étant vide à chaque lancement. */
@Component
public class DataLoader implements CommandLineRunner {

    private final LivreRepository livreRepository;
    private final MembreRepository membreRepository;
    private final EmpruntRepository empruntRepository;

    public DataLoader(LivreRepository livreRepository,
                      MembreRepository membreRepository,
                      EmpruntRepository empruntRepository) {
        this.livreRepository = livreRepository;
        this.membreRepository = membreRepository;
        this.empruntRepository = empruntRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (livreRepository.count() > 0) {
            return;
        }

        Livre l1 = livre("Une si longue lettre", "Mariama Bâ", "978-2-7236-0110-1", 1979);
        Livre l2 = livre("Le Vieux Nègre et la médaille", "Ferdinand Oyono", "978-2-2660-0801-4", 1956);
        Livre l3 = livre("Les Misérables", "Victor Hugo", "978-2-0703-6081-3", 1862);
        Livre l4 = livre("L'Étranger", "Albert Camus", "978-2-0703-6002-8", 1942);
        Livre l5 = livre("Things Fall Apart", "Chinua Achebe", "978-0-3855-4176-3", 1958);
        Livre l6 = livre("Clean Code", "Robert C. Martin", "978-0-1323-5088-4", 2008);
        Livre l7 = livre("Effective Java", "Joshua Bloch", "978-0-1346-8599-1", 2018);
        livre("Le Petit Prince", "Antoine de Saint-Exupéry", "978-2-0704-0850-4", 1943);

        Membre m1 = membre("Aminatou Ngono", "aminatou.ngono@exemple.cm");
        Membre m2 = membre("Brice Tchoumi", "brice.tchoumi@exemple.cm");
        membre("Clarisse Fotso", "clarisse.fotso@exemple.cm");

        LocalDate aujourdhui = LocalDate.now();

        // Un emprunt en retard
        emprunt(l6, m1, aujourdhui.minusDays(30), aujourdhui.minusDays(16));
        // Deux emprunts en cours
        emprunt(l3, m1, aujourdhui.minusDays(5), aujourdhui.plusDays(9));
        emprunt(l7, m2, aujourdhui.minusDays(2), aujourdhui.plusDays(12));
        // Un emprunt déjà rendu
        Emprunt rendu = new Emprunt(l1, m2, aujourdhui.minusDays(40), aujourdhui.minusDays(26));
        rendu.setDateRetourEffective(aujourdhui.minusDays(28));
        empruntRepository.save(rendu);
    }

    private Livre livre(String titre, String auteur, String isbn, int annee) {
        Livre livre = new Livre();
        livre.setTitre(titre);
        livre.setAuteur(auteur);
        livre.setIsbn(isbn);
        livre.setAnneePublication(annee);
        return livreRepository.save(livre);
    }

    private Membre membre(String nom, String email) {
        Membre membre = new Membre();
        membre.setNom(nom);
        membre.setEmail(email);
        return membreRepository.save(membre);
    }

    private void emprunt(Livre livre, Membre membre, LocalDate debut, LocalDate retourPrevu) {
        livre.setDisponible(false);
        livreRepository.save(livre);
        empruntRepository.save(new Emprunt(livre, membre, debut, retourPrevu));
    }
}
