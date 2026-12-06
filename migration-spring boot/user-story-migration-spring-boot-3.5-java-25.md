# [Migration] Migrer `<nom-application>` de Spring Boot 2.3 / Java 8 vers Spring Boot 3.5.16 / Java 25

**Type :** User Story  **Épique :** Migration du socle Spring Boot 3 / Java 25  **Labels :** `migration-spring-boot`, `java-25`
**Lien :** dépend de *[Socle] Créer le POM parent commun `bank-platform-parent`*

## User story
**En tant qu'**équipe de développement,
**je veux** migrer l'application de Spring Boot 2.3.0 / Java 8 vers Spring Boot 3.5.16 / Java 25,
**afin de** sortir d'une pile qui ne reçoit plus de correctifs de sécurité et de rejoindre la plateforme commune.

## Contexte
- État actuel : Java 8, Spring Boot 2.3.0. La branche 2.x n'est plus maintenue en open source depuis la 2.7.18 (novembre 2023).
- Cible : Spring Boot 3.5.16 (compatible de Java 17 à Java 25) et Java 25.
- Une fois migrée, l'application hérite de `bank-platform-parent` (ticket lié).

## Règles à respecter (guide de migration officiel)
1. **Ne pas sauter directement en 3.5.** Monter d'une version mineure à la fois. Pour chaque version, lire la section *« Upgrading from Spring Boot X »* des Release Notes : la documentation Spring demande de relire les notes de toutes les versions sautées.
2. **Passer obligatoirement par la dernière 2.7.x (2.7.18) avant la 3.0**, comme l'exige le guide de migration 3.0.
3. **Passer à Java 17 sur la 2.7.18** (compatible de Java 8 à 21), car Spring Boot 3.0 exige Java 17 au minimum. Java 25 se fait en dernier, sur la 3.5.16.
4. **Supprimer les usages d'API dépréciées à chaque étape** : elles sont retirées dans les versions suivantes.
5. **Ajouter `spring-boot-properties-migrator`** (scope `runtime`) pendant toute la migration. Il signale les propriétés renommées ou supprimées. **Le retirer à la fin.**
6. **Chaque étape doit être stable avant la suivante :** build vert, tests verts, une MR ou un commit tagué par étape.

## Chemin de migration et points d'attention

| # | Étape | Java | Points d'attention principaux | Référence |
|---|---|---|---|---|
| 1 | 2.3.0 → **2.4.x** | 8 | Nouveau traitement des fichiers de configuration (profils ; option de repli `spring.config.use-legacy-processing`) ; moteur JUnit 4 (`junit-vintage-engine`) retiré de `spring-boot-starter-test` ; propriétés Logback renommées ; Flyway 7 | [2.4 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-2.4-Release-Notes) |
| 2 | 2.4 → **2.5.x** | 8 | Initialisation SQL : `spring.sql.init.*` ; `data.sql` s'exécute avant Hibernate, d'où `spring.jpa.defer-datasource-initialization=true` ; `/info` n'est plus exposé par défaut ; `message` retiré des réponses d'erreur | [2.5 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-2.5-Release-Notes) |
| 3 | 2.5 → **2.6.x** | 8 | **Références circulaires interdites** par défaut ; **`PathPatternParser`** par défaut pour Spring MVC (impact sur `mvcMatchers` et Springfox) ; contributeur `env` de `/info` désactivé | [2.6 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-2.6-Release-Notes) |
| 4 | 2.6 → **2.7.18** | 8 | Auto-configurations : fichier `AutoConfiguration.imports` ; **H2 2.x incompatible** avec 1.4 ; `WebSecurityConfigurerAdapter` déprécié, remplacé par `SecurityFilterChain` ; modules Flyway par base de données ; chiffrement activé par défaut avec le driver SQL Server 10 | [2.7 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-2.7-Release-Notes) |
| 5 | **Java 8 → 17** sur 2.7.18 | 17 | JDK et images CI/Docker ; librairies tierces compatibles Java 17 ; conseillé : passer à Spring Security 5.8 avant la 3.0 | [Guide 3.0](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide) |
| 6 | 2.7.18 → **3.0.x** | 17 | **`javax.*` → `jakarta.*`** ; Spring Security 6 ; Hibernate 6.1 (groupId `org.hibernate.orm`) ; plus de correspondance automatique du « / » final des URL ; Spring Batch 5 (`@EnableBatchProcessing` déconseillé) ; plus de `spring.factories` pour les auto-configurations ; propriétés renommées (Redis, Actuator, Micrometer) | [Guide de migration 3.0](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide) |
| 7 | 3.0 → **3.1.x** | 17 | Apache HttpClient 4 n'est plus géré → HttpClient 5 ; `maven.compiler.release` ; Hibernate 6.2 ; groupes Health validés au démarrage | [3.1 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.1-Release-Notes) |
| 8 | 3.1 → **3.2.x** | 17 | **Compilation avec `-parameters` obligatoire** (noms de paramètres) ; nouveau loader des jars imbriqués ; H2 2.2 ; Jetty 12 | [3.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.2-Release-Notes) |
| 9 | 3.2 → **3.3.x** | 17 | Flyway 10 : un module par base de données ; client Prometheus 1.x ; version de Dropwizard Metrics plus gérée | [3.3 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.3-Release-Notes) |
| 10 | 3.3 → **3.4.x** | 17 | `@MockBean` / `@SpyBean` dépréciés → `@MockitoBean` / `@MockitoSpyBean` ; validation imbriquée des `@ConfigurationProperties` selon la spécification (`@Valid`) ; arrêt gracieux ; API dépréciées en 3.2 retirées | [3.4 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.4-Release-Notes) |
| 11 | 3.4 → **3.5.16** | 17 | `heapdump` inaccessible par défaut ; propriétés `.enabled` strictement `true`/`false` ; règles de nommage des profils ; bean `applicationTaskExecutor` seulement | [3.5 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.5-Release-Notes) |
| 12 | **Java 17 → 25** sur 3.5.16 | 25 | JDK 25 en CI et en exécution ; processeurs d'annotations (Lombok…) déclarés explicitement dans le `maven-compiler-plugin` (obligatoire depuis le JDK 23) ; passage sur `bank-platform-parent` | Ticket plateforme |

**Outils recommandés :** recettes OpenRewrite (`org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_5`, `org.openrewrite.java.migrate.UpgradeToJava25`) pour automatiser une partie des étapes, à relire systématiquement ; `spring-boot-properties-migrator` ; assistant de migration d'IntelliJ IDEA.

**Points transverses :**
- Vérifier la compatibilité des dépendances **non gérées** par Spring Boot (Spring Cloud, Springfox → springdoc, drivers, librairies internes).
- Vérifier la couverture de tests **avant** de commencer : c'est le filet de sécurité de chaque étape.

## Critères d'acceptation
- [ ] L'application compile, démarre et passe tous ses tests en **Java 25 / Spring Boot 3.5.16**.
- [ ] Le chemin ci-dessus a été suivi : une MR ou un tag par étape, chacune avec un build et des tests verts.
- [ ] Plus aucun import Jakarta EE en `javax.*` (`javax.persistence`, `javax.validation`, `javax.servlet`…).
- [ ] Plus d'usage d'API Spring Boot ou Spring dépréciées.
- [ ] `spring-boot-properties-migrator` retiré, et aucun avertissement de propriété obsolète au démarrage.
- [ ] Tests de non-régression des parcours principaux validés en recette.
- [ ] L'application hérite de `bank-platform-parent` et ne déclare plus de version de librairie.

## Points d'attention
- **Support de la 3.5 :** le support open source de la branche 3.5 a pris fin en juin 2026. Il faut confirmer la stratégie de support (contrat commercial) ou une montée ultérieure vers 4.x (voir le ticket plateforme).
- **Hors périmètre :** migration vers Spring Boot 4.x.

## Références
- Guide de migration 3.0 : https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide
- Mise à niveau de Spring Boot (documentation officielle) : https://docs.spring.io/spring-boot/upgrading.html
- Release Notes par version : https://github.com/spring-projects/spring-boot/wiki (pages « Spring-Boot-2.x / 3.x-Release-Notes »)
