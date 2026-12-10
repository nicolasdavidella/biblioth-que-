package com.exemple.bibliotheque.repository;

import com.exemple.bibliotheque.model.Emprunt;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    @EntityGraph(attributePaths = {"livre", "membre"})
    List<Emprunt> findByDateRetourEffectiveIsNullOrderByDateRetourPrevueAsc();

    @EntityGraph(attributePaths = {"livre", "membre"})
    List<Emprunt> findByDateRetourEffectiveIsNullAndDateRetourPrevueBeforeOrderByDateRetourPrevueAsc(LocalDate date);

    @EntityGraph(attributePaths = {"livre", "membre"})
    List<Emprunt> findAllByOrderByDateEmpruntDescIdDesc();

    long countByMembreIdAndDateRetourEffectiveIsNull(Long membreId);

    long countByDateRetourEffectiveIsNull();

    long countByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(LocalDate date);

    boolean existsByLivreId(Long livreId);

    boolean existsByMembreId(Long membreId);
}
