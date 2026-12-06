package com.bank.releves.batch;

import java.time.LocalDate;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;

import com.bank.releves.domain.LigneReleve;
import com.bank.releves.domain.Operation;
import com.bank.releves.domain.ReleveFormatter;

/**
 * Style Spring Batch 4 / Spring Boot 2 : @EnableBatchProcessing + JobBuilderFactory / StepBuilderFactory.
 * (Ces deux fabriques n'existent plus dans Spring Batch 5.)
 */
@Configuration
@EnableBatchProcessing
public class ReleveJobConfiguration {

    private final JobBuilderFactory jobs;
    private final StepBuilderFactory steps;

    public ReleveJobConfiguration(JobBuilderFactory jobs, StepBuilderFactory steps) {
        this.jobs = jobs;
        this.steps = steps;
    }

    @Bean
    public FlatFileItemReader<Operation> operationReader() {
        return new FlatFileItemReaderBuilder<Operation>()
                .name("operationReader")
                .resource(new ClassPathResource("operations.csv"))
                .linesToSkip(1)
                .delimited()
                .delimiter(";")
                .names("iban", "dateOperation", "libelle", "montant")
                .fieldSetMapper(fs -> new Operation(
                        fs.readString("iban"),
                        LocalDate.parse(fs.readString("dateOperation")),
                        fs.readString("libelle"),
                        fs.readBigDecimal("montant")))
                .build();
    }

    @Bean
    public ReleveFormatter releveFormatter() {
        return new ReleveFormatter();
    }

    /** Les opérations à 0,00 ne figurent pas sur le relevé (retourner null = ignorer l'élément). */
    @Bean
    public ItemProcessor<Operation, LigneReleve> releveProcessor(ReleveFormatter formatter) {
        return operation -> operation.getMontant().signum() == 0 ? null : formatter.formater(operation);
    }

    @Bean
    public FlatFileItemWriter<LigneReleve> releveWriter(@Value("${releves.fichier-sortie}") String fichierSortie) {
        return new FlatFileItemWriterBuilder<LigneReleve>()
                .name("releveWriter")
                .resource(new FileSystemResource(fichierSortie))
                .headerCallback(writer -> writer.write(LigneReleve.ENTETE))
                .lineAggregator(LigneReleve::toCsv)
                .build();
    }

    @Bean
    public Step genererReleveStep(FlatFileItemReader<Operation> operationReader,
                                  ItemProcessor<Operation, LigneReleve> releveProcessor,
                                  FlatFileItemWriter<LigneReleve> releveWriter) {
        return steps.get("genererReleveStep")
                .<Operation, LigneReleve>chunk(10)
                .reader(operationReader)
                .processor(releveProcessor)
                .writer(releveWriter)
                .build();
    }

    @Bean
    public Job releveJob(Step genererReleveStep, ReleveJobListener listener) {
        return jobs.get("releveJob")
                .incrementer(new RunIdIncrementer())
                .listener(listener)
                .start(genererReleveStep)
                .build();
    }
}
