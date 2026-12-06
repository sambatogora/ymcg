package com.bank.compte.web;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import lombok.Data;

@Data
public class CompteRequest {

    @NotBlank
    @Size(max = 34)
    private String iban;

    @NotBlank
    @Size(max = 100)
    private String titulaire;

    @NotBlank
    @Size(min = 3, max = 3)
    private String devise;

    @DecimalMin("0.00")
    private BigDecimal depotInitial;
}
