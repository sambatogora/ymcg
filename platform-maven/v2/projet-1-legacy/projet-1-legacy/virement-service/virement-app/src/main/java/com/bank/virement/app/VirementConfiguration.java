package com.bank.virement.app;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.bank.virement.domain.VirementService;

@Configuration
public class VirementConfiguration {

    @Bean
    public VirementService virementService(@Value("${virement.plafond:10000}") BigDecimal plafond) {
        return new VirementService(plafond);
    }
}
