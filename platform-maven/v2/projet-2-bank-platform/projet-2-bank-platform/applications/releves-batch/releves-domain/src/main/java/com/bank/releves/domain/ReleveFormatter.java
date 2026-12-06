package com.bank.releves.domain;

import java.math.RoundingMode;

import org.apache.commons.lang3.StringUtils;

/** Met en forme une opération pour le relevé (commons-lang3). */
public class ReleveFormatter {

    static final int LONGUEUR_MAX_LIBELLE = 30;

    public LigneReleve formater(Operation operation) {
        String sens = operation.getMontant().signum() >= 0 ? "CREDIT" : "DEBIT";
        String libelle = StringUtils.abbreviate(
                StringUtils.upperCase(StringUtils.normalizeSpace(operation.getLibelle())), LONGUEUR_MAX_LIBELLE);
        String montant = operation.getMontant().abs().setScale(2, RoundingMode.HALF_EVEN).toPlainString();
        return new LigneReleve(operation.getIban(), operation.getDateOperation().toString(), libelle, sens, montant);
    }
}
