package com.monentreprise.exemple.produit;

import java.math.BigDecimal;

/**
 * Objet métier. Classe classique (pas de record) pour rester compatible Java 11.
 */
public class Produit {

    private Long id;
    private String nom;
    private BigDecimal prix;

    public Produit() {
    }

    public Produit(String nom, BigDecimal prix) {
        this.nom = nom;
        this.prix = prix;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }
}
