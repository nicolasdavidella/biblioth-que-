package com.exemple.bibliotheque.repository;

import com.exemple.bibliotheque.model.Livre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LivreRepository extends JpaRepository<Livre, Long> {

    Optional<Livre> findByIsbn(String isbn);

    List<Livre> findByDisponibleTrueOrderByTitreAsc();

    long countByDisponibleTrue();

    @Query("""
            select l from Livre l
            where lower(l.titre) like lower(concat('%', :q, '%'))
               or lower(l.auteur) like lower(concat('%', :q, '%'))
            order by l.titre
            """)
    List<Livre> rechercher(@Param("q") String q);
}
