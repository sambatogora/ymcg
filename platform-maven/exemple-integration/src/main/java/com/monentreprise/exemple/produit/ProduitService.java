package com.monentreprise.exemple.produit;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

/**
 * Stockage en mémoire : l'exemple ne dépend d'aucune base de données.
 */
@Service
public class ProduitService {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public ProduitService() {
        enregistrer(new Produit("Clavier", new BigDecimal("49.90")));
        enregistrer(new Produit("Souris", new BigDecimal("19.90")));
    }

    public List<Produit> lister() {
        return produits.values().stream()
                .sorted(Comparator.comparing(Produit::getId))
                .collect(Collectors.toList());
    }

    public Optional<Produit> trouver(Long id) {
        return Optional.ofNullable(produits.get(id));
    }

    public Produit creer(Produit produit) {
        return enregistrer(produit);
    }

    private Produit enregistrer(Produit produit) {
        long id = sequence.incrementAndGet();
        produit.setId(id);
        produits.put(id, produit);
        return produit;
    }
}
