package com.bank.platform.audit;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration du starter d'audit (préfixe {@code bank.audit}).
 */
@ConfigurationProperties(prefix = "bank.audit")
public class BankAuditProperties {

    /** Active la trace d'audit des requêtes HTTP. */
    private boolean enabled = true;

    /** En-tête HTTP lu (s'il est fourni) puis renvoyé avec l'identifiant de corrélation. */
    private String correlationHeader = "X-Correlation-Id";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getCorrelationHeader() {
        return correlationHeader;
    }

    public void setCorrelationHeader(String correlationHeader) {
        this.correlationHeader = correlationHeader;
    }
}
