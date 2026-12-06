package com.bank.platform.audit;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Active le filtre d'audit uniquement si :
 *  - l'application est une application web servlet ;
 *  - spring-web est présent ;
 *  - bank.audit.enabled n'est pas à false (actif par défaut).
 * Chargée via META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports.
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(OncePerRequestFilter.class)
@ConditionalOnProperty(prefix = "bank.audit", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(BankAuditProperties.class)
public class BankAuditAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "bankAuditFilter")
    public FilterRegistrationBean<AuditFilter> bankAuditFilter(BankAuditProperties properties) {
        FilterRegistrationBean<AuditFilter> registration =
                new FilterRegistrationBean<>(new AuditFilter(properties.getCorrelationHeader()));
        registration.setName("bankAuditFilter");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registration;
    }
}
