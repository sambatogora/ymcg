package com.bank.compte.service;

import java.math.BigDecimal;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.compte.domain.Compte;
import com.bank.compte.repository.CompteRepository;
import com.bank.compte.web.CompteNotFoundException;
import com.bank.compte.web.CompteRequest;
import com.google.common.base.Preconditions;

@Service
@Transactional(readOnly = true)
public class CompteService {

    private final CompteRepository repository;

    public CompteService(CompteRepository repository) {
        this.repository = repository;
    }

    public List<Compte> lister() {
        return repository.findAll();
    }

    public Compte consulter(String iban) {
        String ibanNormalise = normaliser(iban);
        return repository.findByIban(ibanNormalise)
                .orElseThrow(() -> new CompteNotFoundException(ibanNormalise));
    }

    @Transactional
    public Compte ouvrir(CompteRequest demande) {
        Compte compte = new Compte();
        compte.setIban(normaliser(demande.getIban()));
        compte.setTitulaire(StringUtils.normalizeSpace(demande.getTitulaire()));
        compte.setDevise(StringUtils.upperCase(demande.getDevise()));
        compte.setSolde(demande.getDepotInitial() == null ? BigDecimal.ZERO : demande.getDepotInitial());
        return repository.save(compte);
    }

    /** Supprime les espaces et met l'IBAN en majuscules (commons-lang3 + Guava). */
    static String normaliser(String iban) {
        Preconditions.checkArgument(StringUtils.isNotBlank(iban), "L'IBAN est obligatoire");
        return StringUtils.upperCase(StringUtils.deleteWhitespace(iban));
    }
}
