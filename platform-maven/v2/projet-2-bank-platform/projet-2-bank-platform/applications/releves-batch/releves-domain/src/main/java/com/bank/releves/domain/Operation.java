package com.bank.releves.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Opération bancaire lue dans le fichier d'entrée. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Operation {

    private String iban;

    private LocalDate dateOperation;

    private String libelle;

    private BigDecimal montant;
}
