package com.bank.virement.domain;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;

import com.bank.virement.api.StatutVirement;
import com.bank.virement.api.VirementRequest;
import com.bank.virement.api.VirementResponse;

/**
 * Règles métier d'un virement. Classe Java pure : aucune dépendance à Spring.
 * (Code identique à la version legacy : la migration ne touche pas le métier.)
 */
public class VirementService {

    private final BigDecimal plafond;

    public VirementService(BigDecimal plafond) {
        this.plafond = plafond;
    }

    public VirementResponse executer(VirementRequest demande) {
        String emetteur = normaliser(demande.getIbanEmetteur());
        String beneficiaire = normaliser(demande.getIbanBeneficiaire());

        if (demande.getMontant() == null || demande.getMontant().signum() <= 0) {
            return refus("Montant invalide");
        }
        if (StringUtils.equals(emetteur, beneficiaire)) {
            return refus("IBAN émetteur et bénéficiaire identiques");
        }
        if (demande.getMontant().compareTo(plafond) > 0) {
            return refus("Montant supérieur au plafond de " + plafond.toPlainString());
        }
        String reference = "VIR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        return new VirementResponse(reference, StatutVirement.ACCEPTE, null);
    }

    private static VirementResponse refus(String motif) {
        return new VirementResponse(null, StatutVirement.REFUSE, motif);
    }

    private static String normaliser(String iban) {
        return StringUtils.upperCase(StringUtils.deleteWhitespace(iban));
    }
}
