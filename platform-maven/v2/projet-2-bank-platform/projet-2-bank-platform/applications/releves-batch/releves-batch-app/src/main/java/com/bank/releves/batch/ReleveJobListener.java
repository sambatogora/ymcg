package com.bank.releves.batch;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ReleveJobListener implements JobExecutionListener {

    private static final Logger LOG = LoggerFactory.getLogger(ReleveJobListener.class);

    private final String fichierSortie;

    public ReleveJobListener(@Value("${releves.fichier-sortie}") String fichierSortie) {
        this.fichierSortie = fichierSortie;
    }

    @Override
    public void beforeJob(JobExecution jobExecution) {
        LOG.info("Génération du relevé vers {}", fichierSortie);
        try {
            // commons-io : crée le répertoire de sortie s'il n'existe pas
            FileUtils.forceMkdirParent(new File(fichierSortie));
        } catch (IOException e) {
            throw new IllegalStateException("Répertoire de sortie inaccessible : " + fichierSortie, e);
        }
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() != BatchStatus.COMPLETED) {
            LOG.warn("Job terminé avec le statut {}", jobExecution.getStatus());
            return;
        }
        try {
            // commons-io
            int lignes = FileUtils.readLines(new File(fichierSortie), StandardCharsets.UTF_8).size();
            LOG.info("Relevé généré : {} lignes (en-tête compris)", lignes);
        } catch (IOException e) {
            LOG.warn("Impossible de relire le relevé {}", fichierSortie, e);
        }
    }
}
