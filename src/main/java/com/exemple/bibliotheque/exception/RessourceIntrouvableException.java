package com.exemple.bibliotheque.exception;

/** Aucun enregistrement ne correspond à l'identifiant demandé. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
