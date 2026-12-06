# bank-platform — POM parent commun des applications Spring Boot

`com.bank.platform:bank-platform-parent` centralise, pour toutes les applications :
la version de Spring Boot, les versions des librairies partagées, les surcharges de sécurité,
la configuration des plugins, les règles de build (Maven Enforcer), le SBOM et la publication Artifactory.

Une CVE se corrige **une fois** ici ; chaque application monte ensuite la version de son `<parent>`.

---

## ⚠ Décision requise avant la release 1.0.0 : version de Spring Boot

Le parent hérite de `spring-boot-starter-parent` **3.5.16**, la dernière version open source de la branche 3.5.
Le support open source de cette branche a pris fin en juin 2026 : un correctif de Spring Boot 3.5 publié depuis
n'est disponible qu'avec le support commercial (exemple : CVE-2026-59411, voir `docs/SCENARIOS-CVE.md`).

| Option | Conséquence |
|---|---|
| Rester en 3.5.x **avec** un support commercial (Tanzu Spring ou un tiers) | Ajouter le dépôt du fournisseur au dépôt virtuel Artifactory ; les versions 3.5.17+ deviennent disponibles |
| Passer à la ligne **4.x** (open source) | Migration supplémentaire pour les applications ; publier la plateforme en **2.0.0** (version majeure) |

La version de Spring Boot s'écrit à un seul endroit : la balise `<parent>` de `bank-platform-parent/pom.xml`.

## À adapter avant la première release

Toutes ces valeurs sont marquées `À ADAPTER` dans les fichiers.

| Valeur | Fichier(s) |
|---|---|
| groupId `com.bank.platform` | `pom.xml`, `bank-platform-parent/pom.xml`, POM des tests (`src/it/*/pom.xml`), `docs/renovate-application.json` |
| URL du dépôt Git (`<scm>`) | `pom.xml`, `bank-platform-parent/pom.xml` |
| `<organization>` | `bank-platform-parent/pom.xml` |
| URL et noms des dépôts Artifactory (`artifactory.url`, `artifactory.releases-repo`, `artifactory.snapshots-repo`) | `bank-platform-parent/pom.xml`, `docs/settings-artifactory.xml` |
| Équipe qui valide les modifications | `CODEOWNERS` |

## Utiliser la plateforme dans une application

```xml
<parent>
    <groupId>com.bank.platform</groupId>
    <artifactId>bank-platform-parent</artifactId>
    <version>1.0.0</version>
    <relativePath/>
</parent>

<dependencies>
    <!-- aucune <version> : Spring Boot ou la plateforme les fournissent -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-lang3</artifactId>
    </dependency>
    <!-- starter interne : optionnel, au choix de l'application -->
    <dependency>
        <groupId>com.bank.platform</groupId>
        <artifactId>bank-audit-spring-boot-starter</artifactId>
    </dependency>
</dependencies>
```

Règles pour les applications :
- ne jamais écrire de `<version>` pour une dépendance gérée ; si c'est nécessaire, en parler à l'équipe socle ;
- déclarer **sa propre** section `<scm>`, sinon celle de la plateforme serait héritée ;
- choisir ses starters : le parent ne contient **aucune** section `<dependencies>`.

## Contenu du parent

| Bloc | Contenu |
|---|---|
| `<parent>` | `spring-boot-starter-parent` 3.5.16 : versions Spring Boot, configuration des plugins |
| Socle | `java.version` = 25 ; `project.build.outputTimestamp` (builds reproductibles) |
| Versions maison | commons-io, Guava ; starters internes via `bank-starters.version` |
| Surcharges CVE | `commons-lang3.version` = 3.18.0 (CVE-2025-48924) |
| Compilation | Lombok et `spring-boot-configuration-processor` déclarés en processeurs d'annotations (obligatoire depuis le JDK 23) |
| Enforcer | Maven ≥ 3.6.3, Java ≥ 25, pas de dépendance en double, pas de SNAPSHOT dans une version publiée, **dépendances interdites** (log4j-core < 2.17.1, log4j 1.x, commons-lang3 < 3.18.0, commons-io < 2.14.0, `javax.servlet` / `javax.persistence` / `javax.validation`) |
| SBOM | CycloneDX : `META-INF/sbom/application.cdx.json` dans chaque jar |
| Release | `maven-release-plugin`, tags `v<version>` |
| Publication | `distributionManagement` Artifactory (releases / snapshots) |

## Construire et tester la plateforme

Prérequis : JDK 25, Maven 3.6.3 minimum (3.9.x recommandée), accès à Artifactory (`docs/settings-artifactory.xml`).

```bash
mvn clean install
```

Le build lance les **tests de la plateforme** (`bank-platform-parent/src/it`, via `maven-invoker-plugin`).
Chaque cas est un petit projet qui hérite du parent :

| Cas | Résultat attendu |
|---|---|
| `application-conforme` | build OK sans aucune version écrite ; Lombok fonctionne sur JDK 25 ; tests JUnit 5 OK ; commons-lang3 3.18.0, commons-io et Guava fournis par la plateforme ; SBOM généré |
| `refus-commons-io-vulnerable` | échec : commons-io 2.6 interdit |
| `refus-log4j-vulnerable` | échec : log4j-core 2.14.1 interdit |
| `refus-javax` | échec : `javax.validation` interdit |
| `refus-dependance-dupliquee` | échec : dépendance déclarée deux fois |

Pour sauter ces tests : `-Dinvoker.skip=true`. Les logs de chaque cas sont dans `bank-platform-parent/target/it/<cas>/build.log`.

**Recommandé :** fixer la version de Maven du projet avec le Maven Wrapper (une commande, à committer) :

```bash
mvn wrapper:wrapper -Dmaven=3.9.11
```

## Politique de versionnement

| Version | Quand |
|---|---|
| **Patch** (1.0.**x**) | Correctif de sécurité, patch de Spring Boot, nouvelle version d'un starter interne |
| **Mineure** (1.**x**.0) | Nouvelle librairie gérée, nouvelle règle Enforcer, nouvelle version mineure de Spring Boot |
| **Majeure** (**x**.0.0) | Version majeure de Spring Boot ou de Java, suppression d'une librairie gérée, règle qui peut casser des builds |

Chaque release est décrite dans `CHANGELOG.md` : versions modifiées, et CVE corrigées.

## Processus de release (CI)

1. Mettre à jour `CHANGELOG.md` sur la branche principale.
2. Lancer la release depuis la racine :
   ```bash
   mvn -B release:prepare release:perform
   ```
   Le plugin retire `-SNAPSHOT`, met à jour `project.build.outputTimestamp`, exécute les tests de la plateforme,
   crée le tag `v1.0.0`, publie `bank-platform-parent` sur Artifactory, puis passe en `1.0.1-SNAPSHOT`.
3. Annoncer la release (canal de l'équipe, lien vers le CHANGELOG).

**Ordre avec `bank-starters`** (dépôt séparé) :
- première fois : publier la plateforme 1.0.0, puis `bank-starters` 1.0.0 (qui hérite de la plateforme 1.0.0) ;
- correctif d'un starter : publier `bank-starters` 1.0.1, puis mettre `bank-starters.version` à 1.0.1 dans le parent
  et publier la plateforme en patch.

## Mettre à jour les applications

- **Automatique (recommandé)** : Renovate ouvre une merge request dans chaque application à chaque release de la
  plateforme. Exemple de configuration : `docs/renovate-application.json`.
- **Manuel** : `mvn versions:update-parent` dans l'application, ou modification de `<parent><version>`.

Chaque application passe ensuite sa CI et est redéployée : rien n'est automatique en production, et c'est voulu
(builds reproductibles et traçables).

## Sécurité

- Le SBOM CycloneDX de chaque application est l'entrée naturelle de votre outil d'analyse (JFrog Xray,
  Dependency-Track, OWASP Dependency-Check…). L'analyse doit tourner dans la CI des applications et de la plateforme.
- `docs/SCENARIOS-CVE.md` décrit la marche à suivre selon l'origine de la faille.

## Tester en local, sans Git ni Artifactory

```bash
# 1. Plateforme en 1.0.0 dans le dépôt local ~/.m2
cd bank-platform
mvn versions:set -DnewVersion=1.0.0 -DprocessAllModules -DgenerateBackupPoms=false
mvn clean install

# 2. Starters en 1.0.0
cd ../bank-starters
mvn versions:set -DnewVersion=1.0.0 -DprocessAllModules -DgenerateBackupPoms=false
mvn clean install
```

Les applications du lab (projet 2), qui référencent la plateforme 1.0.0, se construisent ensuite normalement.

## Fichiers

```
bank-platform/
├── pom.xml                               racine de release (scm, maven-release-plugin) — non publiée
├── bank-platform-parent/
│   ├── pom.xml                           LE parent publié
│   └── src/it/                           tests de la plateforme (5 cas)
├── CHANGELOG.md
├── CODEOWNERS
└── docs/
    ├── SCENARIOS-CVE.md                  que faire selon l'origine d'une vulnérabilité
    ├── settings-artifactory.xml          exemple de ~/.m2/settings.xml
    └── renovate-application.json         exemple de configuration Renovate pour une application
```
