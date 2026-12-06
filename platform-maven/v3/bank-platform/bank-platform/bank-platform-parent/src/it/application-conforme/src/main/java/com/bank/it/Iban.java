package com.bank.it;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;

import com.google.common.base.Preconditions;

import lombok.Value;

/** Utilise Lombok, commons-lang3, Guava et commons-io : chaque librairie doit être fournie par la plateforme. */
@Value
public class Iban {

    String valeur;

    public static Iban de(String brut) {
        Preconditions.checkArgument(StringUtils.isNotBlank(brut), "IBAN obligatoire");
        return new Iban(StringUtils.upperCase(StringUtils.deleteWhitespace(brut)));
    }

    public void ecrireDans(File fichier) throws IOException {
        FileUtils.writeStringToFile(fichier, getValeur(), StandardCharsets.UTF_8);
    }
}
