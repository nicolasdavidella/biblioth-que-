package com.exemple.bibliotheque.controller;

import com.exemple.bibliotheque.exception.BusinessException;
import com.exemple.bibliotheque.exception.RessourceIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(RessourceIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable(RessourceIntrouvableException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "erreur";
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String regleMetier(BusinessException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "erreur";
    }
}
