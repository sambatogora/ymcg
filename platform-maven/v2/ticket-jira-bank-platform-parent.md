# [Socle] Créer le POM parent commun `bank-platform-parent`

**Type :** Story technique  **Labels :** `socle-technique`, `migration-spring-boot`, `securite`  **Priorité :** à définir

## Contexte
Les applications back-end déclarent chacune leur version de Spring Boot et de leurs librairies (Lombok, commons-lang3, Jackson…), en dur, avec des versions dupliquées ou divergentes. Corriger une CVE impose de modifier N POM dans N dépôts.

## Objectif
Créer un POM parent unique, publié sur Artifactory, qui centralise les versions, la configuration du build et les règles de sécurité. Une CVE se corrige une fois dans le parent ; chaque application n'a plus qu'à monter la version de son `<parent>`.

## Exigences
1. Nouveau dépôt `bank-platform`, artefact `com.bank.platform:bank-platform-parent` (packaging `pom`), versionnement sémantique.
2. Le parent hérite de `spring-boot-starter-parent` : **seul endroit** où la version de Spring Boot est écrite.
3. `java.version` = 25.
4. `dependencyManagement` + propriétés pour les librairies **non gérées** par Spring Boot (commons-io, Guava…).
5. Surcharges de versions gérées par Spring Boot, via les propriétés officielles, uniquement pour corriger une CVE, chacune commentée avec sa référence. Exemple : `commons-lang3.version` = 3.18.0 pour CVE-2025-48924.
6. `pluginManagement` : processeurs d'annotations déclarés explicitement (Lombok, `spring-boot-configuration-processor`), obligatoire à partir du JDK 23.
7. Règles Maven Enforcer héritées par toutes les applications :
   - Maven ≥ 3.6.3, Java ≥ 25 ;
   - `banDuplicatePomDependencyVersions` ;
   - `bannedDependencies` : `log4j-core` < 2.17.1, `log4j:log4j`, `commons-lang3` < 3.18.0, `commons-io` < 2.14.0, `javax.servlet` / `javax.persistence` / `javax.validation`.
8. `distributionManagement` Artifactory (releases / snapshots).
9. **Interdit dans le parent :** code métier et section `<dependencies>`. Le parent ne gère que des versions ; chaque application choisit ses starters.
10. README : utilisation, processus de release, scénarios CVE (en pièce jointe : *README projet 2 - scenarios CVE.md*).

## Critères d'acceptation
- [ ] `mvn clean deploy` publie `bank-platform-parent:1.0.0` sur Artifactory.
- [ ] Une application pilote hérite du parent et se construit **sans aucune `<version>` de librairie** dans son POM.
- [ ] `mvn help:effective-pom` affiche la version de Spring Boot et Java 25 venant du parent.
- [ ] `mvn dependency:tree` affiche commons-lang3 3.18.0.
- [ ] Le build de l'application pilote **échoue** si : JDK < 25 ; `commons-io` 2.6 est forcé ; `log4j-core` 2.14.1 est ajouté.
- [ ] Monter une version dans le parent puis publier une release 1.0.1 suffit : l'application récupère la correction en changeant seulement la version de son `<parent>`.
- [ ] README relu et validé par l'équipe.

## Hors périmètre
- Migration des applications existantes (un ticket par application).
- Starters internes (ex. audit HTTP) : tickets séparés. Le parent gère seulement leur version.

## Points ouverts
- **Version cible de Spring Boot.** Le support open source de la branche 3.5 s'est terminé en juin 2026. Garder la 3.5 suppose un support commercial (Tanzu ou un tiers) ; sinon, il faut cibler la ligne 4.x.
- Version de Maven sur la CI (minimum 3.6.3, 3.9.x recommandée).
- Noms exacts des dépôts Artifactory et groupId définitif.

## Sous-tâches proposées
1. Créer le dépôt et le POM parent (exigences 1 à 6).
2. Ajouter les règles Enforcer et la configuration Artifactory (exigences 7 et 8).
3. Valider sur une application pilote (critères d'acceptation).
4. Rédiger le README et le processus de release (exigence 10).
