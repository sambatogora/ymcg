package com.bank.virement.api;

import java.math.BigDecimal;

// MIGRATION : javax.validation -> jakarta.validation
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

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
