package com.bank.compte;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CompteControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listeLesComptesInitiaux() throws Exception {
        mvc.perform(get("/api/comptes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void consulteUnCompteParIban() throws Exception {
        mvc.perform(get("/api/comptes/{iban}", "fr7630006000011234567890189"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulaire").value("Alice Martin"));
    }

    @Test
    void renvoie404PourUnCompteInconnu() throws Exception {
        mvc.perform(get("/api/comptes/{iban}", "FR0000000000000000000000000"))
                .andExpect(status().isNotFound());
    }

    @Test
    void ouvreUnCompte() throws Exception {
        String json = """
                {"iban":"FR76 1820 6000 0012 3456 7890 112","titulaire":"  Damien   Sow ",
                 "devise":"eur","depotInitial":50.00}
                """;
        mvc.perform(post("/api/comptes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.iban").value("FR7618206000001234567890112"))
                .andExpect(jsonPath("$.titulaire").value("Damien Sow"))
                .andExpect(jsonPath("$.devise").value("EUR"));
    }

    @Test
    void refuseUneDemandeInvalide() throws Exception {
        String json = """
                {"iban":"","titulaire":"X","devise":"EURO"}
                """;
        mvc.perform(post("/api/comptes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    /** Preuve que le starter interne bank-audit-spring-boot-starter est actif. */
    @Test
    void leStarterDAuditRenvoieUnIdentifiantDeCorrelation() throws Exception {
        mvc.perform(get("/api/comptes").header("X-Correlation-Id", "lab-42"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Correlation-Id", "lab-42"));
    }
}
