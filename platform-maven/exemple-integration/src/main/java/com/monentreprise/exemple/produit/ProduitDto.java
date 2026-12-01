package com.monentreprise.exemple.produit;

import java.math.BigDecimal;

// Point de migration Boot 3 : javax.validation -> jakarta.validation
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

public class ProduitDto {

    private Long id;

    @NotBlank
    private String nom;

    @NotNull
    @Positive
    private BigDecimal prix;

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
