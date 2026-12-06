package com.bank.releves.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ReleveFormatterTest {

    private final ReleveFormatter formatter = new ReleveFormatter();

    @Test
    void formateUnDebit() {
        LigneReleve ligne = formatter.formater(new Operation(
                "FR7630006000011234567890189", LocalDate.of(2026, 11, 4), "CB   Supermarche   du   centre",
                new BigDecimal("-86.4")));

        assertThat(ligne.getSens()).isEqualTo("DEBIT");
        assertThat(ligne.getMontant()).isEqualTo("86.40");
        assertThat(ligne.getLibelle()).isEqualTo("CB SUPERMARCHE DU CENTRE");
        assertThat(ligne.toCsv()).isEqualTo("FR7630006000011234567890189;2026-11-04;CB SUPERMARCHE DU CENTRE;DEBIT;86.40");
    }

    @Test
    void tronqueLesLibellesTropLongs() {
        LigneReleve ligne = formatter.formater(new Operation(
                "FR7630004000031234567890143", LocalDate.of(2026, 11, 12),
                "Virement recu de Bruno Diallo pour la location", new BigDecimal("750")));

        assertThat(ligne.getSens()).isEqualTo("CREDIT");
        assertThat(ligne.getLibelle()).hasSize(ReleveFormatter.LONGUEUR_MAX_LIBELLE).endsWith("...");
    }
}
