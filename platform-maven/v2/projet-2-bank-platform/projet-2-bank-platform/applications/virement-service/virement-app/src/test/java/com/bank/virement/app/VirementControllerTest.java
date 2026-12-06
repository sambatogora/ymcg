package com.bank.virement.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class VirementControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void accepteUnVirementValide() throws Exception {
        String json = """
                {"ibanEmetteur":"FR7630006000011234567890189",
                 "ibanBeneficiaire":"FR7610107001011234567890129","montant":250.00,"motif":"Loyer"}
                """;
        mvc.perform(post("/api/virements").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("ACCEPTE"))
                .andExpect(jsonPath("$.motifRefus").doesNotExist())
                // ajouté par bank-audit-spring-boot-starter
                .andExpect(header().exists("X-Correlation-Id"));
    }

    @Test
    void refuseUnVirementVersLeMemeCompte() throws Exception {
        String json = """
                {"ibanEmetteur":"FR7630006000011234567890189",
                 "ibanBeneficiaire":"FR7630006000011234567890189","montant":10}
                """;
        mvc.perform(post("/api/virements").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.statut").value("REFUSE"));
    }

    @Test
    void rejetteUneDemandeSansMontant() throws Exception {
        String json = """
                {"ibanEmetteur":"FR7630006000011234567890189",
                 "ibanBeneficiaire":"FR7610107001011234567890129"}
                """;
        mvc.perform(post("/api/virements").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }
}
