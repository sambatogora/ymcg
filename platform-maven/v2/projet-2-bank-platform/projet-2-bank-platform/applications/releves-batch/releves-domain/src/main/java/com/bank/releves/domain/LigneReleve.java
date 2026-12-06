package com.bank.releves.domain;

import lombok.Value;

/** Ligne du relevé produit par le batch. */
@Value
public class LigneReleve {

    public static final String ENTETE = "iban;date;libelle;sens;montant";

    String iban;
    String date;
    String libelle;
    String sens;
    String montant;

    public String toCsv() {
        return String.join(";", iban, date, libelle, sens, montant);
    }
}
