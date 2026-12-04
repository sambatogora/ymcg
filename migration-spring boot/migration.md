# Migration Java 8 → 17 — application en Spring Boot 2.3.0

## En bref (pour le daily)

- **Impossible de passer en Java 17 en restant en Spring Boot 2.3.0.** La 2.3 est officiellement supportée jusqu'à Java 14 (elle reste compatible 8 et 11).
- **Sans toucher à Spring Boot**, la seule montée supportée est **Java 11**.
- **Pour Java 17**, il faut monter Spring Boot en **2.5.5 minimum**. Cible recommandée : **2.7.18** (dernière 2.x, compatible Java 8 à 21, toujours en `javax.*`, pas de passage à Jakarta).
- **Support entreprise** : il ne sauve pas la 2.3, dont le support entreprise est déjà terminé. La 2.7 est couverte, jusqu'au 30/06/2029 selon un revendeur (à confirmer sur spring.io).

---

## 1. Compatibilité Java par version de Spring Boot (doc officielle)

| Spring Boot | Java max supporté | Spring Framework |
|---|---|---|
| 2.3.x | 14 | 5.2.x |
| 2.4.0 | 15 | 5.3.x |
| **2.5.5** | **17** (première version) | 5.3.10+ |
| **2.7.18** | **21** | 5.3.31+ |
| 3.0 | Java 17 **minimum** | 6.0.x |

## 2. Options

| Option | Spring Boot | Java | Ce que ça implique |
|---|---|---|---|
| A | reste en 2.3.0 | 11 | Aucune montée de Spring Boot |
| B (recommandée) | 2.7.18 | 17 | Montée 2.3 → 2.4 → 2.5 → 2.6 → 2.7 ; prépare le passage à Boot 3 (qui exige Java 17) |

## 3. Changements cassants entre 2.3 et 2.7 (release notes officielles)

**2.4**
- Le moteur JUnit Vintage n'est plus inclus dans `spring-boot-starter-test` : il faut le déclarer pour garder des tests JUnit 4.
- Nouveau traitement de `application.properties` / `.yml` (une propriété permet de revenir au mode legacy).
- Si Flyway 5 : passer d'abord en Flyway 6.
- Le code déprécié en 2.2 est supprimé.
- Le `DefaultServlet` du conteneur n'est plus enregistré par défaut.

**2.5**
- Initialisation `schema.sql` / `data.sql` : passage de `spring.datasource.*` à `spring.sql.init.*`.

**2.6**
- Dépendances circulaires entre beans interdites par défaut (contournement : `spring.main.allow-circular-references=true`, Spring recommande plutôt de casser le cycle).
- Spring MVC : `PathPatternParser` par défaut au lieu d'`AntPathMatcher`.
- Le code déprécié en 2.4 est supprimé.

**2.7**
- ⚠️ Release notes pas encore relues.

**Spring Cloud (si utilisé)**
- Hoxton ne couvre que les 2.2 / 2.3. Pour Boot 2.6 / 2.7, il faut **2021.0.3 ou plus**.

## 4. Points à traiter pour Java 17

- **Lombok** : 1.18.22 minimum (première version avec le support du JDK 17).
- **JaCoCo** : 0.8.8 minimum (la 0.8.7 ne gère Java 17 qu'en expérimental).
- **Modules Java EE retirés depuis Java 11** (JAXB, JAX-WS, Common Annotations, Activation, etc.) : ajouter les dépendances Maven correspondantes.
- **Encapsulation forte (JEP 403)** : `--illegal-access` est obsolète depuis Java 17, on ne peut plus ouvrir d'un coup tous les packages internes du JDK. Une librairie qui y accède par réflexion casse ; `--add-opens` sert au cas par cas.

## 5. Support entreprise (Broadcom / Tanzu Spring)

- Le support open source de toute la branche 2.x s'est arrêté avec la **2.7.18 (23/11/2023)**.
- **2.3** : support entreprise terminé (août 2022 d'après versionlog.com ; le tableau officiel de spring.io n'a pas pu être lu).
- L'extension de support annoncée en 2025 ne concerne que les versions encore supportées à ce moment-là : celles alignées sur **2.7 et 3.5**.
- **2.7** : en support entreprise depuis novembre 2023. Les nouvelles versions sortent dans le dépôt Broadcom, avec un abonnement payant. Spring ajoute 5 ans de support entreprise à la dernière version mineure de chaque version majeure. Date de fin : **30/06/2029 selon NEC** (revendeur), à confirmer.
- Ce que contient le support entreprise : correctifs de bugs et de sécurité, et versions LTS trimestrielles. Rien dans les sources lues n'indique qu'il élargit les versions de Java supportées.

## 6. À confirmer / non vérifié

- Release notes de la 2.7.
- Date officielle de fin du support entreprise 2.7 (onglet *Support* de spring.io/projects/spring-boot ou portail Broadcom).
- Versions minimales de surefire / failsafe et de MapStruct pour Java 17.
- Conseils personnels, non tirés de la doc :
  - utiliser `<release>17</release>` ;
  - d'abord exécuter sur JRE 17 en gardant la compilation en 8 ;
  - passer l'image Docker de base en JRE 17.

---

## Sources

**Officielles**
- Spring Boot 2.3.0 : https://spring.io/blog/2020/05/15/spring-boot-2-3-0-available-now
- System requirements 2.3 : https://docs.spring.io/spring-boot/docs/2.3.0.RC1/reference/html/getting-started.html
- System requirements 2.4 : https://docs.spring.io/spring-boot/docs/2.4.0-M4/reference/html/getting-started.html
- System requirements 2.5.5 : https://docs.spring.io/spring-boot/docs/2.5.5/reference/htmlsingle/
- System requirements 2.7.18 : https://docs.spring.io/spring-boot/docs/2.7.x/reference/html/getting-started.html
- Release notes 2.4 : https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-2.4-Release-Notes
- Release notes 2.5 : https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-2.5-Release-Notes
- Release notes 2.6 : https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-2.6-Release-Notes
- Release notes 3.0 : https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Release-Notes
- Lire les release notes de chaque version sautée : https://docs.spring.io/spring-boot/docs/2.5.7/reference/html/upgrading.html
- Compatibilité Spring Cloud : https://spring.io/projects/spring-cloud
- Fin de l'OSS 2.x : https://spring.io/blog/2023/11/23/spring-boot-2-7-18-available-now/
- Politique de support : https://spring.io/support-policy
- Mise à jour 2025 : https://spring.io/blog/2025/02/13/support-policy-updates
- Support entreprise 2.7 : https://spring.io/blog/2024/12/10/spring-support-updates
- Lombok : https://projectlombok.org/changelog
- JaCoCo : https://www.jacoco.org/jacoco/trunk/doc/changes.html
- JEP 320 (retrait Java EE) : https://openjdk.org/jeps/320
- JEP 403 (encapsulation forte) : https://openjdk.org/jeps/403

**Tierces (à confirmer)**
- Fin du support entreprise 2.3 : https://versionlog.com/spring-boot/2.3/
- Fin du support entreprise 2.7 (NEC) : https://jpn.nec.com/spring/column/springsupport04.html
