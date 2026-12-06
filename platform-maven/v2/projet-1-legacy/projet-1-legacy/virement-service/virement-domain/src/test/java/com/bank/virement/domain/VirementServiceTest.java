package com.bank.virement.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.bank.virement.api.StatutVirement;
import com.bank.virement.api.VirementRequest;
import com.bank.virement.api.VirementResponse;

class VirementServiceTest {

    private final VirementService service = new VirementService(new BigDecimal("10000"));

    @Test
    void accepteUnVirementValide() {
        VirementResponse reponse = service.executer(new VirementRequest(
                "FR7630006000011234567890189", "FR7610107001011234567890129", new BigDecimal("250.00"), "Loyer"));

        assertThat(reponse.getStatut()).isEqualTo(StatutVirement.ACCEPTE);
        assertThat(reponse.getReference()).startsWith("VIR-");
    }

    @Test
    void refuseUnVirementVersLeMemeCompteMemeAvecUnFormatDifferent() {
        VirementResponse reponse = service.executer(new VirementRequest(
                "FR7630006000011234567890189", "fr76 3000 6000 0112 3456 7890 189", new BigDecimal("10"), null));

        assertThat(reponse.getStatut()).isEqualTo(StatutVirement.REFUSE);
        assertThat(reponse.getMotifRefus()).contains("identiques");
    }

    @Test
    void refuseUnMontantSuperieurAuPlafond() {
        VirementResponse reponse = service.executer(new VirementRequest(
                "FR7630006000011234567890189", "FR7610107001011234567890129", new BigDecimal("10000.01"), null));

        assertThat(reponse.getStatut()).isEqualTo(StatutVirement.REFUSE);
        assertThat(reponse.getMotifRefus()).contains("plafond");
    }
}
