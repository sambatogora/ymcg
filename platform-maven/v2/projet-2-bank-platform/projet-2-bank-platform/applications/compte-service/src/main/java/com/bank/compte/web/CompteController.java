package com.bank.compte.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bank.compte.domain.Compte;
import com.bank.compte.service.CompteService;

// MIGRATION : javax.validation.Valid -> jakarta.validation.Valid
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/comptes")
public class CompteController {

    private final CompteService service;

    public CompteController(CompteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Compte> lister() {
        return service.lister();
    }

    @GetMapping("/{iban}")
    public Compte consulter(@PathVariable("iban") String iban) {
        return service.consulter(iban);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Compte ouvrir(@Valid @RequestBody CompteRequest demande) {
        return service.ouvrir(demande);
    }
}
