package com.monentreprise.exemple;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootVersion;

/**
 * Vérifie que le parent impose bien ce qu'il promet.
 * Les valeurs attendues viennent du pom (maven-surefire-plugin,
 * systemPropertyVariables) : lancé hors Maven, le test est ignoré.
 */
class PlatformParentTest {

    @Test
    void laVersionDeSpringBootCorrespondALaLigneDuParent() {
        String parentVersion = System.getProperty("platform.parent.version");
        assumeTrue(parentVersion != null, "Lancer avec Maven (mvn verify)");

        // platform-parent 2.7.0 -> Spring Boot 2.7.x
        String generation = parentVersion.substring(0, parentVersion.lastIndexOf('.'));

        assertThat(SpringBootVersion.getVersion()).startsWith(generation + ".");
    }

    @Test
    void leBytecodeCibleLaVersionJavaDuParent() throws IOException {
        String release = System.getProperty("platform.java.release");
        assumeTrue(release != null, "Lancer avec Maven (mvn verify)");

        // Version de classe = version Java + 44 (Java 8 -> 52, 11 -> 55, 17 -> 61)
        int attendu = versionJava(release) + 44;

        assertThat(versionDeClasse(ExempleApplication.class)).isEqualTo(attendu);
    }

    private static int versionJava(String valeur) {
        // Accepte "1.8" comme "8"
        return valeur.startsWith("1.")
                ? Integer.parseInt(valeur.substring(2))
                : Integer.parseInt(valeur);
    }

    private static int versionDeClasse(Class<?> classe) throws IOException {
        String fichier = classe.getSimpleName() + ".class";
        try (InputStream in = classe.getResourceAsStream(fichier);
             DataInputStream data = new DataInputStream(in)) {
            data.readInt();               // 0xCAFEBABE
            data.readUnsignedShort();     // version mineure
            return data.readUnsignedShort(); // version majeure
        }
    }
}
