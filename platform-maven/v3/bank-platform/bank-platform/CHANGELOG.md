# Changelog — bank-platform

Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/). Versionnement sémantique : voir `README.md`.

Chaque entrée indique les versions modifiées et, pour un correctif de sécurité, la CVE concernée.

## [1.0.0] — non publiée

### Socle
- Parent : `spring-boot-starter-parent` **3.5.16** (⚠ décision de support à prendre avant publication, voir README).
- Java **25**.

### Versions gérées par la plateforme
- commons-io **2.22.0**
- Guava **33.8.0-jre**
- Starters internes (`bank-starters`) : **1.0.0** (`bank-audit-spring-boot-starter`)

### Surcharges de sécurité (à retirer dès que Spring Boot embarque la correction)
- commons-lang3 **3.18.0** : CVE-2025-48924. Spring Boot 3.5.16 gère 3.17.0.

### Règles de build (Maven Enforcer)
- Maven ≥ 3.6.3, Java ≥ 25.
- Pas de dépendance déclarée deux fois ; pas de SNAPSHOT dans une version publiée.
- Dépendances interdites : log4j-core < 2.17.1, log4j 1.x, commons-lang3 < 3.18.0, commons-io < 2.14.0,
  `javax.servlet-api`, `javax.persistence-api`, `javax.validation:validation-api`.

### Outillage
- Processeurs d'annotations explicites (Lombok, `spring-boot-configuration-processor`).
- SBOM CycloneDX dans chaque jar.
- Builds reproductibles (`project.build.outputTimestamp`).
- `maven-release-plugin` (tags `v<version>`), publication Artifactory.
- Tests de la plateforme (`src/it`) : 1 cas conforme, 4 cas refusés.
