package com.bank.releves.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bank.releves.domain.LigneReleve;

@SpringBootTest(properties = {
        "spring.batch.job.enabled=false",
        "releves.fichier-sortie=target/test-releves/releve.csv"
})
@SpringBatchTest
class ReleveJobTest {

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Test
    void genereLeReleveSansLesOperationsANull() throws Exception {
        JobExecution execution = jobLauncherTestUtils.launchJob(jobLauncherTestUtils.getUniqueJobParameters());

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        List<String> lignes = Files.readAllLines(Path.of("target/test-releves/releve.csv"), StandardCharsets.UTF_8);
        // 8 opérations en entrée, 1 à 0,00 ignorée -> en-tête + 7 lignes
        assertThat(lignes).hasSize(8);
        assertThat(lignes.getFirst()).isEqualTo(LigneReleve.ENTETE);
        assertThat(lignes).contains("FR7630006000011234567890189;2026-11-04;CB SUPERMARCHE DU CENTRE;DEBIT;86.42");
    }
}
