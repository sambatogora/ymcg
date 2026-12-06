package com.bank.releves.batch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RelevesBatchApplication {

    public static void main(String[] args) {
        // Renvoie le code retour du job au système (0 si COMPLETED)
        System.exit(SpringApplication.exit(SpringApplication.run(RelevesBatchApplication.class, args)));
    }
}
