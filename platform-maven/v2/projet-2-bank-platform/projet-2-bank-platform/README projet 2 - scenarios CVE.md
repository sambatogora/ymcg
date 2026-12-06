# Projet 2 — Lab « plateforme » : bank-platform + applications migrées (Java 25 / Spring Boot 3.5.16)

Ce projet montre l'état **après migration** :

- une **plateforme** (`bank-platform`) publiée une fois, qui porte la version de Spring Boot, les versions des
  librairies partagées, la configuration des plugins et les règles de build ;
- les **mêmes trois applications** que dans le projet 1 (une mono-module, deux multi-modules), migrées vers
  Java 25 et Spring Boot 3.5.16, **sans aucune version de librairie écrite dans leurs POM**.

## 1. Architecture

```
projet-2-bank-platform/
├── bank-platform/                         ← dépôt "plateforme", publié sur Artifactory
│   ├── pom.xml                            agrégation du build de la plateforme
│   ├── bank-platform-parent/pom.xml       LE parent : hérite de spring-boot-starter-parent 3.5.16
│   └── bank-audit-spring-boot-starter/    starter interne (audit HTTP), activable par projet
├── applications/
│   ├── pom.xml                            agrégation du LAB uniquement (pas un parent)
│   ├── compte-service/                    MONO-MODULE  (REST + JPA/H2 + starter d'audit)
│   ├── virement-service/                  MULTI-MODULE (api / domain / app + starter d'audit)
│   └── releves-batch/                     MULTI-MODULE (domain / batch-app, SANS starter d'audit)
└── docs/settings-artifactory.xml          exemple de settings.xml pour Artifactory
```

Chaîne d'héritage :

```
spring-boot-starter-parent 3.5.16          (versions Spring Boot + config des plugins)
        └── bank-platform-parent 1.0.0     (Java 25, versions maison, surcharges CVE, Enforcer, Artifactory)
              ├── compte-service           (mono-module)
              ├── virement-service         (POM racine multi-module)
              │     ├── virement-api / virement-domain / virement-app
              ├── releves-batch
              │     ├── releves-domain / releves-batch-app
              └── bank-audit-spring-boot-starter
```

## 2. Prérequis et démarrage

- **JDK 25** : le parent impose Java 25 (`requireJavaVersion [25,)`).
- **Maven 3.6.3 minimum** : c'est le minimum de Spring Boot 3.5 pour Maven, et le parent l'impose. Une
  version 3.9.x est recommandée ; Maven 4 est encore en release candidate.
- Accès à Maven Central ou à votre miroir Artifactory (`docs/settings-artifactory.xml`).

```bash
# 1) Publier la plateforme dans le dépôt local (~/.m2) : parent + starter
cd bank-platform
mvn clean install

# 2) Construire et tester les 3 applications (elles résolvent bank-platform-parent:1.0.0 depuis ~/.m2)
cd ../applications
mvn clean verify

# 3) Lancer une application
mvn -f compte-service spring-boot:run                          # http://localhost:8081
mvn -f virement-service install -DskipTests
mvn -f virement-service/virement-app spring-boot:run           # http://localhost:8082
mvn -f releves-batch install -DskipTests
mvn -f releves-batch/releves-batch-app spring-boot:run         # écrit target/releves/releve.csv puis s'arrête
```

```bash
curl -i http://localhost:8081/api/comptes -H 'X-Correlation-Id: demo-1'
# -> en-tête de réponse X-Correlation-Id: demo-1
# -> dans les logs : AUDIT correlationId=demo-1 method=GET uri=/api/comptes status=200 durationMs=...
```

Commandes utiles pour voir ce que la plateforme apporte :

```bash
mvn -f applications/compte-service help:effective-pom          # POM complet après héritage
mvn -f applications/compte-service dependency:tree             # versions réellement résolues
mvn -f applications/compte-service dependency:tree -Dincludes=org.apache.commons:commons-lang3
mvn -f applications/compte-service versions:display-dependency-updates
```

## 3. Ce que contient la plateforme (`bank-platform-parent/pom.xml`)

| Bloc | Contenu | Pourquoi |
|---|---|---|
| (1) `<parent>` | `spring-boot-starter-parent` **3.5.16** | seul endroit où la version de Spring Boot est écrite |
| (2) Socle | `java.version = 25` | niveau Java commun |
| (3) Versions maison | `commons-io.version`, `guava.version` + `dependencyManagement` | librairies que Spring Boot ne gère pas |
| (4) Surcharges CVE | `commons-lang3.version = 3.18.0` | corrige CVE-2025-48924 sans attendre Spring Boot |
| Starters internes | `bank-audit-spring-boot-starter` géré via `bank-platform.version` | les applications l'ajoutent sans version |
| Plugins | `maven-compiler-plugin` : Lombok et `spring-boot-configuration-processor` déclarés en processeurs d'annotations | depuis le JDK 23, javac ne lance plus les processeurs trouvés dans le classpath |
| Enforcer | Maven ≥ 3.6.3, Java ≥ 25, pas de doublons, **dépendances interdites** (log4j-core < 2.17.1, log4j 1.x, commons-lang3 < 3.18.0, commons-io < 2.14.0, résidus `javax.*`) | garde-fous appliqués à toutes les applications |
| (5) Artifactory | `distributionManagement` (releases / snapshots) | hérité par tous, plus de copier-coller |

Les applications ne déclarent que **ce dont elles ont besoin** (starters, librairies), **sans version**.
Choisir « web ou pas », « audit ou pas », c'est simplement ajouter ou non la dépendance :
`releves-batch` n'a ni `spring-boot-starter-web` ni le starter d'audit.

Le starter d'audit se désactive aussi par configuration : `bank.audit.enabled=false`.

## 4. Avant / après

| | Projet 1 (legacy) | Projet 2 (plateforme) |
|---|---|---|
| Endroits où la version de Spring Boot est écrite | 3 (2 syntaxes) | **1** (`bank-platform-parent`) |
| Versions de librairies écrites dans les applications | 12 (dont 2 versions divergentes de commons-lang3 et de Lombok) | **0** |
| Versions de plugins écrites dans les applications | 3 | **0** |
| Règles de sécurité au build | aucune | Enforcer hérité par tous |
| Seule version « technique » d'une application | — | celle de la plateforme dans `<parent>` |

## 5. Ce que la migration a changé (en plus des POM)

| Changement | Où le voir |
|---|---|
| `javax.persistence` / `javax.validation` → `jakarta.*` | `Compte.java`, `CompteRequest.java`, `VirementRequest.java`, contrôleurs |
| `javax.validation:validation-api` → `jakarta.validation:jakarta.validation-api` | `virement-api/pom.xml` |
| Spring Batch 5 : plus de `@EnableBatchProcessing` (avec Spring Boot 3, il désactive l'auto-configuration), `JobBuilderFactory`/`StepBuilderFactory` → `JobBuilder`/`StepBuilder` + `JobRepository`, transaction manager passé au `chunk` | `ReleveJobConfiguration.java` |
| `data.sql` s'exécute avant Hibernate depuis Spring Boot 2.5 → `spring.jpa.defer-datasource-initialization=true` | `compte-service/application.properties` |
| Processeurs d'annotations explicites (JDK 23+) | `bank-platform-parent/pom.xml` |
| Plus de `junit-vintage` à exclure, plus de repackage à déclarer à la main | POM des applications |

Outils pour aller plus vite sur les vrais projets : `spring-boot-properties-migrator` (propriétés renommées,
à retirer après migration) et les recettes OpenRewrite `org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_5`
et `org.openrewrite.java.migrate.UpgradeToJava25`. Le guide officiel demande de passer par la dernière 2.7.x
avant Spring Boot 3.

## 6. Cycle de release de la plateforme

1. Modifier `bank-platform-parent/pom.xml` (version de Spring Boot, propriété de version, règle Enforcer…).
2. Monter la version de la plateforme **partout** dans `bank-platform/` : `mvn versions:set -DnewVersion=1.0.1`,
   puis mettre `bank-platform.version` à la même valeur.
   La règle `check-platform-version` fait échouer le build si on oublie.
3. `mvn clean deploy` (publication sur Artifactory, voir `docs/settings-artifactory.xml`).
4. Dans chaque application : `<parent>…<version>1.0.1</version></parent>`, à la main ou avec
   `mvn versions:update-parent` ; Renovate ou Dependabot peuvent ouvrir ces merge requests automatiquement.
5. CI des applications (tests), puis déploiement.

**Rien n'est automatique pour les applications, et c'est voulu.** Chaque application est figée sur une release
de la plateforme : build reproductible, montée de version tracée et testée. On centralise la décision, la
correction et la validation ; le redéploiement reste par application.
N'utilisez pas de plage de versions, ni `LATEST`/`RELEASE`, ni de SNAPSHOT dans le `<parent>` pour rendre la
mise à jour « automatique » : le build ne serait plus reproductible.

---

## 7. Scénarios : une vulnérabilité est détectée… que fait-on ?

Chaque scénario utilise une CVE réelle. Les versions affectées viennent des avis officiels (liens en §9).

### Scénario 1 — Faille dans Spring Boot lui-même

- **Exemple :** CVE-2026-22731 (gravité High, publiée le 19 mars 2026) : contournement d'authentification via
  les chemins des groupes Health d'Actuator. Touche 3.5.0 à 3.5.11, corrigée en **3.5.12** (open source).
  Elle n'est exploitable que si un groupe Health personnalisé est exposé sur un chemin additionnel et qu'un
  endpoint authentifié de l'application se trouve sous ce chemin.
- **Situation :** imaginons la plateforme 1.0.0 encore en 3.5.11.
- **On modifie (1 fichier) :** `bank-platform-parent/pom.xml`
  ```xml
  <parent>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-parent</artifactId>
      <version>3.5.12</version>   <!-- était 3.5.11 -->
  </parent>
  ```
  puis release 1.0.1 de la plateforme (§6) et montée du `<parent>` dans chaque application.
- **Effet :** Spring Boot **et toutes les dépendances qu'il gère** (Spring Framework, Spring Security, Tomcat,
  Jackson, Logback…) passent en même temps à la combinaison testée par l'équipe Spring.
- **Dans le projet 1 :** 3 endroits à modifier (2 balises `<parent>` + la propriété `spring-boot.version`).

### Scénario 2 — Faille dans une librairie gérée par Spring Boot, pas encore corrigée par Spring Boot

- **Exemple (appliqué dans ce lab) :** CVE-2025-48924, commons-lang3 de 3.0 à 3.17.x
  (`ClassUtils.getClass(...)` peut lever un `StackOverflowError`), corrigée en **3.18.0**.
  Spring Boot 3.5.16 gère commons-lang3 **3.17.0**.
- **On modifie (1 ligne) :** une propriété dans `bank-platform-parent/pom.xml` ; son nom vient de l'annexe
  « Version Properties » de la doc Spring Boot :
  ```xml
  <commons-lang3.version>3.18.0</commons-lang3.version>
  ```
  et une règle Enforcer empêche tout retour en arrière : `org.apache.commons:commons-lang3:[,3.18.0)`.
- **Vérifier :** `mvn -f applications/compte-service dependency:tree -Dincludes=org.apache.commons:commons-lang3`
- **Précaution :** chaque release de Spring Boot est testée avec un jeu précis de versions. Une surcharge doit
  donc passer la CI de toutes les applications, et être **retirée** dès que Spring Boot embarque la correction.
- **Dans le projet 1 :** 3 POM, avec 3 versions de départ différentes (3.9, 3.10, 3.9).

### Scénario 3 — Faille dans un composant embarqué (Tomcat)

- **Exemple :** CVE-2025-24813 (Tomcat, partial PUT : exécution de code à distance possible), corrigée en
  Tomcat 10.1.35 pour la branche 10.1. Broadcom précise que Spring Boot n'utilise pas le servlet par défaut de
  Tomcat et n'est donc pas vulnérable dans sa configuration par défaut. Le scanner de la banque le signalera
  pourtant.
- **On modifie (1 ligne) :** `<tomcat.version>10.1.xx</tomcat.version>` dans `bank-platform-parent/pom.xml`.
- **Mieux :** si un patch de Spring Boot embarque déjà la correction, appliquer le scénario 1.
  Spring Boot 3.5.16 embarque déjà Tomcat 10.1.55 : l'exemple est illustratif.

### Scénario 4 — Faille dans une librairie gérée par la plateforme

- **Exemple :** CVE-2024-47554 (commons-io, `XmlStreamReader` : consommation CPU excessive), versions 2.0 à
  2.13.x, corrigée en **2.14.0**. Le projet 1 utilise commons-io 2.6.
- **On modifie (1 ligne) :** `<commons-io.version>…</commons-io.version>` dans la plateforme (déjà en 2.22.0).
- **Garde-fou, à tester vous-même :** dans `releves-batch-app/pom.xml`, forcez `<version>2.6</version>` sur
  commons-io, puis lancez `mvn verify` : le build **échoue** sur la règle `bannedDependencies`
  (`commons-io:commons-io:[,2.14.0)`). Une application ne peut plus réintroduire une version vulnérable.

### Scénario 5 — Faille dans une dépendance transitive que personne ne gère

- **Situation :** une librairie tierce non gérée tire `org.exemple:lib-x:1.2.0`, vulnérable, corrigée en 1.2.5.
- **On modifie :** on ajoute l'artefact au `dependencyManagement` de la plateforme :
  ```xml
  <dependency>
      <groupId>org.exemple</groupId>
      <artifactId>lib-x</artifactId>
      <version>1.2.5</version>
  </dependency>
  ```
  Maven applique le `dependencyManagement` en priorité sur la médiation des dépendances transitives : toutes les
  applications prennent la 1.2.5 sans rien déclarer. On peut ajouter une règle `bannedDependencies` sur
  `[,1.2.5)` pour bloquer tout retour en arrière.

### Scénario 6 — Interdire une famille de versions dangereuses (type Log4Shell)

- **Exemple :** CVE-2021-44228 (Log4Shell) et ses suites sur `log4j-core`.
- **Déjà en place :** `bannedDependencies` refuse `org.apache.logging.log4j:log4j-core:[,2.17.1)` et
  `log4j:log4j` (1.x, en fin de vie), **même en transitif**.
- **À tester vous-même :** ajoutez `org.apache.logging.log4j:log4j-core` en `<version>2.14.1</version>` dans une
  application, puis lancez `mvn verify` : le build échoue avant même les tests.

### Scénario 7 — Faille dans un starter interne

- **Situation :** un défaut est trouvé dans `bank-audit-spring-boot-starter` (par exemple une donnée sensible
  écrite dans les logs).
- **On modifie :** le code du starter, puis release 1.0.1 de la plateforme. Le starter est publié avec la même
  version que le parent (via `bank-platform.version`).
- **Effet :** une application qui monte son `<parent>` en 1.0.1 reçoit le starter corrigé sans toucher à ses
  dépendances. Les applications qui ne l'utilisent pas (`releves-batch`) ne sont pas concernées.

### Scénario 8 — Le correctif n'existe qu'avec le support commercial

- **Exemple :** CVE-2026-59411 (gravité **Critical**, publiée le 19 novembre 2026). Sur Cloud Foundry, la
  sécurité web par défaut est désactivée pour une application servlet qui utilise Actuator. Touche **3.5.0 à
  3.5.17**. Correctifs : **3.5.18 réservée au support Enterprise** ; en open source, seulement 4.1.3 et 4.0.10.
- **Contexte :** l'équipe Spring a présenté 3.5.16 comme la dernière release open source de la branche 3.5
  (support open source terminé fin juin 2026).
- **Options :**
  1. **Contournement** prévu par l'avis : définir sa propre configuration de sécurité. Les applications
     servlet avec une configuration de sécurité personnalisée ne sont pas concernées.
  2. **Support commercial** (Tanzu Spring ou un tiers) : son dépôt est ajouté au dépôt virtuel Artifactory,
     puis on applique le scénario 1 avec la version corrigée.
  3. **Migrer la plateforme** vers Spring Boot 4.x dans une version **majeure** (`bank-platform` 2.0.0).
     Les deux lignes (1.x sur 3.5, 2.x sur 4.x) coexistent, et chaque application migre à son rythme.
- **À retenir :** la plateforme centralise un correctif, elle ne peut pas en fabriquer un. Pour une faille dans le
  code de Spring Boot lui-même, il faut une version de Spring Boot corrigée.

### Scénario 9 — Faille dans le JDK

- Hors Maven : le correctif passe par la mise à jour du JDK sur les agents de build et dans l'image d'exécution.
- Côté build, la plateforme peut interdire un JDK non patché, par exemple
  `<requireJavaVersion><version>[25.0.5,)</version></requireJavaVersion>`.

### Récapitulatif

| Niveau de la faille | Où corriger | Projet 2 | Projet 1 |
|---|---|---|---|
| Spring Boot | `<parent>` de la plateforme | 1 ligne | 3 endroits |
| Dépendance gérée par Spring Boot | propriété `xxx.version` de la plateforme | 1 ligne | 1 ligne par projet qui l'utilise |
| Librairie gérée par la plateforme | propriété de la plateforme | 1 ligne | 1 ligne par projet, versions divergentes |
| Transitive non gérée | `dependencyManagement` de la plateforme | 1 bloc | exclusions ou surcharges dans chaque projet |
| Starter interne | code du starter + release | 1 release | — |
| Correctif uniquement commercial | support, contournement ou montée majeure | décision unique | décision × N projets |

Dans tous les cas, **chaque application monte ensuite la version de son `<parent>`, passe sa CI et est redéployée.**

## 8. Limites et points d'attention

- **Spring Boot 3.5 n'a plus de support open source** depuis fin juin 2026 (voir scénario 8). Le lab reste en
  3.5.16, la cible que vous avez fixée. En production bancaire, il faut soit un contrat de support, soit la
  ligne 4.x.
- **Toute surcharge de version** (scénarios 2 à 5) sort de la combinaison testée par Spring : CI obligatoire,
  et retrait dès que possible.
- **Le parent ne contient que des versions, des plugins et des règles**, jamais de code métier : c'est ce qui
  limite le couplage entre équipes.
- **Variante BOM :** un projet qui a déjà un autre parent imposé peut importer un BOM de plateforme au lieu
  d'hériter du parent. Il perd alors la configuration des plugins et les surcharges par propriété.

## 9. Références

- Spring Boot 3.5 — Maven plugin, « Using the parent POM » et « Using Spring Boot without the parent POM » :
  https://docs.spring.io/spring-boot/3.5/maven-plugin/using.html
- Spring Boot 3.5 — propriétés de versions : https://docs.spring.io/spring-boot/3.5/appendix/dependency-versions/properties.html
- Spring Boot — créer son starter : https://docs.spring.io/spring-boot/3.5/reference/features/developing-auto-configuration.html
- Maven — mécanisme de dépendances, `dependencyManagement`, scope `import`, BOM :
  https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html
- Maven Enforcer — règles : https://maven.apache.org/enforcer/enforcer-rules/index.html
- Guide de migration Spring Boot 3.0 : https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide
- Avis de sécurité Spring : https://spring.io/security (CVE-2026-22731, CVE-2026-59411)
- CVE-2025-48924 (commons-lang3) : https://nvd.nist.gov/vuln/detail/CVE-2025-48924
- CVE-2024-47554 (commons-io) : https://commons.apache.org/io/security.html
- CVE-2025-24813 (Tomcat) et position de Broadcom pour Spring Boot :
  https://support.broadcom.com/web/ecx/support-content-notification/-/external/content/SecurityAdvisories/0/25536
- Fin du support open source de la 3.5 : https://spring.io/blog/2026/06/25/spring-boot-3-5-16-available-now/
- Exemples publics du même modèle (parent d'entreprise qui hérite de `spring-boot-starter-parent`) :
  `pcalouche/spring-forge` sur GitHub, et le parent Snowdrop de Red Hat.

## Origine du code

Les applications reprennent la structure de trois guides officiels Spring (`gs-accessing-data-jpa`,
`gs-multi-module`, `gs-batch-processing`), migrée vers Java 25 et Spring Boot 3.5.16. Le domaine métier et la
plateforme ont été écrits pour le lab.
