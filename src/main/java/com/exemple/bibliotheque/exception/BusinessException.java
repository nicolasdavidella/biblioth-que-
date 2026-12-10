package com.exemple.bibliotheque.exception;

/** Règle métier non respectée (livre déjà emprunté, suppression impossible, etc.). */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
