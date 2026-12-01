package com.monentreprise.exemple.produit;

import static org.hamcrest.Matchers.startsWith;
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

/**
 * Test d'intégration : démarre le contexte Spring complet avec les versions
 * fournies par le parent (web, validation, MapStruct, springdoc, actuator).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProduitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listeLesProduits() throws Exception {
        mockMvc.perform(get("/api/produits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Clavier"));
    }

    @Test
    void renvoie404PourUnProduitInconnu() throws Exception {
        mockMvc.perform(get("/api/produits/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creeUnProduit() throws Exception {
        mockMvc.perform(post("/api/produits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Ecran\",\"prix\":199.90}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/produits/")))
                .andExpect(jsonPath("$.nom").value("Ecran"));
    }

    @Test
    void refuseUnProduitInvalide() throws Exception {
        // Vérifie que Bean Validation (javax en Boot 2, jakarta en Boot 3) est actif
        mockMvc.perform(post("/api/produits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"prix\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void exposeLaDocumentationOpenApi() throws Exception {
        // Vérifie que la version de springdoc fournie par le parent est compatible
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/produits']").exists());
    }

    @Test
    void exposeLesInfosDeBuild() throws Exception {
        // Vérifie l'exécution build-info déclarée dans le pluginManagement du parent
        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.build.artifact").value("exemple-integration"));
    }
}
