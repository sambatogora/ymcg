package com.bank.virement.api;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VirementRequest {

    @NotBlank
    private String ibanEmetteur;

    @NotBlank
    private String ibanBeneficiaire;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal montant;

    @Size(max = 140)
    private String motif;
}
