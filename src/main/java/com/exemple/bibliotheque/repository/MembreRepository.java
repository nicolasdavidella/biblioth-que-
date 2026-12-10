package com.exemple.bibliotheque.repository;

import com.exemple.bibliotheque.model.Membre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MembreRepository extends JpaRepository<Membre, Long> {

    Optional<Membre> findByEmailIgnoreCase(String email);
}
