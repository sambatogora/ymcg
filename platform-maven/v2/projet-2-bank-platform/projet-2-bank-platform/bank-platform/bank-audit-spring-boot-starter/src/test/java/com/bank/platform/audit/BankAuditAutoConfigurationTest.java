package com.bank.platform.audit;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

class BankAuditAutoConfigurationTest {

    private final WebApplicationContextRunner webRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(BankAuditAutoConfiguration.class));

    @Test
    void activeLeFiltreParDefautDansUneApplicationWeb() {
        webRunner.run(context -> assertThat(context).hasBean("bankAuditFilter"));
    }

    @Test
    void sedesactiveParPropriete() {
        webRunner.withPropertyValues("bank.audit.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean("bankAuditFilter"));
    }

    @Test
    void resteInactifHorsApplicationWeb() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(BankAuditAutoConfiguration.class))
                .run(context -> assertThat(context).doesNotHaveBean("bankAuditFilter"));
    }

    @Test
    void lEnTeteDeCorrelationEstConfigurable() {
        webRunner.withPropertyValues("bank.audit.correlation-header=X-Request-Id")
                .run(context -> assertThat(context.getBean(BankAuditProperties.class).getCorrelationHeader())
                        .isEqualTo("X-Request-Id"));
    }
}
