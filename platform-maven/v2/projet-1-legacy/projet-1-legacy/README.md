# Projet 1 — Lab « legacy » (Java 8 / Spring Boot 2.3.0)

Ce projet reproduit l'état **avant migration** : trois applications Spring Boot indépendantes, chacune
avec ses propres versions écrites en dur, dupliquées et parfois divergentes.
Il sert de point de comparaison avec le **projet 2** (plateforme `bank-platform` + applications migrées).

> Le code est volontairement simple : il ne sert qu'à montrer la structure des POM.
> Les problèmes sont signalés directement dans les POM par des commentaires `⚠`.

## Contenu

```
projet-1-legacy/
├── pom.xml                      POM d'agrégation du LAB uniquement (pas un parent)
├── compte-service/              application MONO-MODULE  (REST + JPA/H2)
│   └── pom.xml                  parent = spring-boot-starter-parent 2.3.0.RELEASE
├── virement-service/            application MULTI-MODULE
│   ├── pom.xml                  PAS de parent Spring : importe le BOM spring-boot-dependencies
│   ├── virement-api/            DTO + validation (javax.*)
│   ├── virement-domain/         règles métier, Java pur
│   └── virement-app/            application Spring Boot (REST)
└── releves-batch/               application MULTI-MODULE
    ├── pom.xml                  parent = spring-boot-starter-parent 2.3.0.RELEASE
    ├── releves-domain/          modèle + mise en forme
    └── releves-batch-app/       job Spring Batch 4 (@EnableBatchProcessing, JobBuilderFactory)
```

Dans la réalité, chaque application est un dépôt Git séparé. Le `pom.xml` racine sert seulement à tout
construire en une commande ; aucune application n'en hérite.

## Prérequis

- **JDK 8** (Spring Boot 2.3.0 est validé de Java 8 à Java 14).
- **Maven 3.6.3 ou plus récent**.
- Accès à Maven Central, ou à votre miroir Artifactory (voir `settings.xml`).

## Construire et lancer

```bash
# depuis la racine projet-1-legacy/
mvn clean verify                      # compile et teste les 3 applications (7 modules)

# lancer une application
mvn -f compte-service spring-boot:run                        # http://localhost:8081
mvn -f virement-service install -DskipTests
mvn -f virement-service/virement-app spring-boot:run         # http://localhost:8082
mvn -f releves-batch install -DskipTests
mvn -f releves-batch/releves-batch-app spring-boot:run       # écrit target/releves/releve.csv puis s'arrête
```

Exemples d'appels :

```bash
curl http://localhost:8081/api/comptes
curl http://localhost:8081/api/comptes/FR7630006000011234567890189
curl -X POST http://localhost:8082/api/virements -H 'Content-Type: application/json' \
     -d '{"ibanEmetteur":"FR7630006000011234567890189","ibanBeneficiaire":"FR7610107001011234567890129","montant":250}'
```

## Où sont les versions ? (le problème)

| Ce qui est versionné | Où c'est écrit | Remarque |
|---|---|---|
| **Spring Boot** | `compte-service/pom.xml` (parent), `releves-batch/pom.xml` (parent), `virement-service/pom.xml` (propriété `spring-boot.version`) | 3 endroits, 2 syntaxes différentes |
| commons-lang3 | compte-service **3.9**, virement-domain **3.10**, releves-domain **3.9** | Spring Boot 2.3.0 gère 3.10 : deux projets la **rétrogradent** |
| Lombok | compte-service **1.18.12**, virement-api **1.18.10**, releves-domain **1.18.12** | versions divergentes |
| Jackson | compte-service (jackson-databind 2.11.0), virement-api (jackson-annotations 2.11.0) | recopie de ce que Spring Boot gère déjà : bloquera les futures montées |
| validation-api | virement-api 2.0.1.Final | idem |
| spring-batch-test | releves-batch-app 4.2.2.RELEASE | idem |
| Guava, commons-io | compte-service (28.2-jre), releves-batch-app (2.6) | non gérées par Spring Boot : chaque projet choisit |
| Plugins Maven | virement-service : compiler 3.8.1, surefire 2.22.2, jar 3.2.0, spring-boot-maven-plugin | un import de BOM n'apporte pas la config des plugins |

Au total : **12 versions de librairies écrites en dur**, **3 versions de plugins**, **3 endroits pour la version de Spring Boot**.

## Ce qu'implique une CVE dans ce modèle

Exemple réel : **CVE-2025-48924** (commons-lang3, versions 3.0 à 3.17.x ; corrigée en 3.18.0).
Pour corriger, il faut modifier **3 POM dans 3 dépôts**, chacun avec une version de départ différente,
sans garantie qu'un 4ᵉ projet oublié ne reste pas vulnérable.
Pour une CVE de Spring Boot lui-même, il faut toucher 3 endroits écrits de 2 façons différentes.

Le projet 2 montre la même chose avec **une seule modification** dans la plateforme.

## Vulnérabilités connues de cette pile (exemples vérifiés)

Ces composants sont ceux qu'apporte Spring Boot 2.3.0 ou que les POM fixent en dur. Les CVE ci-dessous
sont publiques ; leur exploitabilité dépend de la configuration (indiquée quand elle est connue).

| Composant (version du lab) | CVE | Versions affectées → correction |
|---|---|---|
| Spring Framework 5.2.6 | CVE-2022-22965 (« Spring4Shell ») | 5.2.0–5.2.19 et 5.3.0–5.3.17. Exploitation documentée sur JDK 9+ avec déploiement WAR sous Tomcat |
| Tomcat embarqué 9.0.35 | CVE-2025-24813 (partial PUT) | 9.0.0.M1–9.0.98 → 9.0.99. Spring Boot n'utilise pas le servlet par défaut de Tomcat : non exploitable dans sa configuration par défaut, mais signalé par les scanners |
| jackson-databind 2.11.0 | CVE-2020-36518 | < 2.12.6.1 (et 2.13.0–2.13.2.0) → 2.12.6.1 / 2.13.2.1 |
| H2 1.4.200 | CVE-2021-42392 (console H2, JNDI) | 1.1.100–2.0.204 → 2.0.206 (exploitable si la console H2 est exposée) |
| commons-lang3 3.9 / 3.10 | CVE-2025-48924 | 3.0 → 3.17.x → 3.18.0 |
| commons-io 2.6 | CVE-2024-47554 | 2.0 → 2.13.x → 2.14.0 |
| Guava 28.2-jre | CVE-2023-2976 | < 32.0.0 → 32.0.0 (32.0.1 recommandée) |

## Origine du code

La structure reprend trois guides officiels Spring, dans leur version de 2020 (époque Spring Boot 2.3.x) :
`spring-guides/gs-accessing-data-jpa` (mono-module JPA), `spring-guides/gs-multi-module`
(librairie + application) et `spring-guides/gs-batch-processing` (Spring Batch). Le domaine métier
(comptes, virements, relevés) et les versions en dur ont été ajoutés pour le lab.
