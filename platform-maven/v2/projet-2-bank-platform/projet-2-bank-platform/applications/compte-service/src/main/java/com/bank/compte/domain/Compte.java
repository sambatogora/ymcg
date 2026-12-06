package com.bank.compte.domain;

import java.math.BigDecimal;

// MIGRATION : javax.persistence -> jakarta.persistence (Spring Boot 3 / Jakarta EE 10)
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "compte")
@Getter
@Setter
@NoArgsConstructor
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 34)
    private String iban;

    @Column(nullable = false, length = 100)
    private String titulaire;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal solde;

    @Column(nullable = false, length = 3)
    private String devise;
}
