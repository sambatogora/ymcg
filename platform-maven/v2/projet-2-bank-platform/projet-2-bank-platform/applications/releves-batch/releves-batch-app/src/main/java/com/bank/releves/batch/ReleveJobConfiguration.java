package com.bank.releves.batch;

import java.time.LocalDate;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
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
import org.springframework.transaction.PlatformTransactionManager;

import com.bank.releves.domain.LigneReleve;
import com.bank.releves.domain.Operation;
import com.bank.releves.domain.ReleveFormatter;

/**
 * MIGRATION Spring Batch 4 -> 5 (Spring Boot 3) :
 *  - plus de @EnableBatchProcessing (avec Spring Boot 3, il DÉSACTIVE l'auto-configuration de Spring Batch) ;
 *  - JobBuilderFactory / StepBuilderFactory supprimées : on utilise JobBuilder et StepBuilder
 *    avec le JobRepository, et le PlatformTransactionManager est passé explicitement au chunk.
 */
@Configuration
public class ReleveJobConfiguration {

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
    public Step genererReleveStep(JobRepository jobRepository,
                                  PlatformTransactionManager transactionManager,
                                  FlatFileItemReader<Operation> operationReader,
                                  ItemProcessor<Operation, LigneReleve> releveProcessor,
                                  FlatFileItemWriter<LigneReleve> releveWriter) {
        return new StepBuilder("genererReleveStep", jobRepository)
                .<Operation, LigneReleve>chunk(10, transactionManager)
                .reader(operationReader)
                .processor(releveProcessor)
                .writer(releveWriter)
                .build();
    }

    @Bean
    public Job releveJob(JobRepository jobRepository, Step genererReleveStep, ReleveJobListener listener) {
        return new JobBuilder("releveJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(listener)
                .start(genererReleveStep)
                .build();
    }
}
