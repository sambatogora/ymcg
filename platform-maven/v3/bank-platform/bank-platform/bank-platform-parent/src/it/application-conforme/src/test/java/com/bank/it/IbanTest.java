package com.bank.it;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.io.File;
import java.nio.file.Files;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class IbanTest {

    @Test
    void normaliseLIban() {
        assertThat(Iban.de("fr76 3000 6000 0112 3456 7890 189").getValeur())
                .isEqualTo("FR7630006000011234567890189");
    }

    @Test
    void refuseUnIbanVide() {
        assertThatIllegalArgumentException().isThrownBy(() -> Iban.de("  "));
    }

    @Test
    void ecritLIbanDansUnFichier(@TempDir File dossier) throws Exception {
        File fichier = new File(dossier, "iban.txt");
        Iban.de("FR7630006000011234567890189").ecrireDans(fichier);
        assertThat(Files.readString(fichier.toPath())).isEqualTo("FR7630006000011234567890189");
    }
}
