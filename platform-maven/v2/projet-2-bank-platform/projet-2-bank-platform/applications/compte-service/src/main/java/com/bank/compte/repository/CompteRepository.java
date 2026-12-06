package com.bank.compte.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.compte.domain.Compte;

public interface CompteRepository extends JpaRepository<Compte, Long> {

    Optional<Compte> findByIban(String iban);
}
