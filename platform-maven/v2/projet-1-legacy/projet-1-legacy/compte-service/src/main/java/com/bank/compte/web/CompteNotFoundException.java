package com.bank.compte.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CompteNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CompteNotFoundException(String iban) {
        super("Compte introuvable : " + iban);
    }
}
