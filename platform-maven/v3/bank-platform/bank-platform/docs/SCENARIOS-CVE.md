# Scénarios : une vulnérabilité est détectée… que fait-on ?

Principe : **on corrige dans la plateforme, on publie une release, chaque application monte la version de son
`<parent>`**, passe sa CI et est redéployée. Les CVE citées sont réelles. Vérifiez toujours les versions affectées
dans l'avis officiel avant d'agir.

## 1. Faille dans Spring Boot lui-même
- **Exemple :** CVE-2026-22731 (High, 19 mars 2026). Contournement d'authentification via les chemins des groupes
  Health d'Actuator. Touche 3.5.0 à 3.5.11, corrigée en **3.5.12** (open source).
- **Action :** changer la version de `spring-boot-starter-parent` dans le `<parent>` de `bank-platform-parent`,
  puis publier un patch de la plateforme.
- **Effet :** Spring Boot **et toutes les dépendances qu'il gère** (Spring Framework, Spring Security, Tomcat,
  Jackson…) passent ensemble à une combinaison testée par l'équipe Spring.

## 2. Faille dans une librairie gérée par Spring Boot, pas encore corrigée par Spring Boot
- **Exemple (appliqué en 1.0.0) :** CVE-2025-48924, commons-lang3 de 3.0 à 3.17.x, corrigée en **3.18.0**.
  Spring Boot 3.5.16 gère 3.17.0.
- **Action :** surcharger la propriété officielle (annexe « Version Properties » de la doc Spring Boot) :
  `<commons-lang3.version>3.18.0</commons-lang3.version>`. Ajouter une règle `bannedDependencies` sur `[,3.18.0)`
  pour empêcher tout retour en arrière.
- **Précaution :** une surcharge sort de la combinaison testée par Spring. CI de toutes les applications
  obligatoire, et retrait de la surcharge dès que Spring Boot embarque la correction (noter le retrait dans le CHANGELOG).

## 3. Faille dans un composant embarqué (Tomcat)
- **Exemple :** CVE-2025-24813 (Tomcat, partial PUT), corrigée en 10.1.35 pour la branche 10.1. Broadcom indique
  que Spring Boot n'y est pas exposé dans sa configuration par défaut, mais le scanner la signalera.
- **Action :** préférer un patch de Spring Boot qui embarque la correction (scénario 1) ; sinon, surcharger
  `<tomcat.version>` dans la plateforme (mêmes précautions qu'au scénario 2).

## 4. Faille dans une librairie gérée par la plateforme
- **Exemple :** CVE-2024-47554, commons-io de 2.0 à 2.13.x, corrigée en **2.14.0**.
- **Action :** modifier `<commons-io.version>` dans la plateforme.
- **Garde-fou :** la règle `commons-io:commons-io:[,2.14.0)` fait échouer le build d'une application qui forcerait
  une version vulnérable. Le test `src/it/refus-commons-io-vulnerable` le prouve.

## 5. Faille dans une dépendance transitive que personne ne gère
- **Situation :** une librairie tierce tire `org.exemple:lib-x:1.2.0`, vulnérable, corrigée en 1.2.5.
- **Action :** ajouter `org.exemple:lib-x:1.2.5` au `dependencyManagement` de la plateforme. Maven applique le
  `dependencyManagement` en priorité sur la médiation des dépendances transitives : toutes les applications prennent
  la 1.2.5 sans rien déclarer. Ajouter une règle `bannedDependencies` sur `[,1.2.5)`.

## 6. Interdire une famille de versions dangereuses (type Log4Shell)
- **Exemple :** CVE-2021-44228 et suivantes sur `log4j-core`.
- **Déjà en place :** `log4j-core` < 2.17.1 et `log4j:log4j` 1.x sont interdits, **même en transitif**.
  Le test `src/it/refus-log4j-vulnerable` le prouve.

## 7. Faille dans un starter interne
- **Action :**
  1. corriger dans le dépôt `bank-starters`, puis publier `bank-starters` 1.0.1 ;
  2. mettre `bank-starters.version` à 1.0.1 dans la plateforme et publier un patch ;
  3. monter le `<parent>` dans les applications.
- Les applications qui n'utilisent pas le starter ne sont pas concernées par le correctif, mais montent quand même la
  version pour rester alignées.

## 8. Le correctif n'existe qu'avec le support commercial
- **Exemple :** CVE-2026-59411 (Critical, 19 novembre 2026). Sur Cloud Foundry, la sécurité web par défaut est
  désactivée pour une application servlet qui utilise Actuator. Touche 3.5.0 à 3.5.17. Correctif 3.5.18 réservé au
  support Enterprise ; en open source, seulement 4.1.3 et 4.0.10.
- **Options :**
  1. le contournement prévu par l'avis (définir sa propre configuration de sécurité) ;
  2. le support commercial : son dépôt est ajouté au dépôt virtuel Artifactory, puis on applique le scénario 1 ;
  3. une plateforme **2.0.0** sur Spring Boot 4.x, chaque application migrant à son rythme.
- **À retenir :** la plateforme centralise un correctif, elle ne peut pas en fabriquer un.

## 9. Faille dans le JDK
- **Action :** hors Maven, mettre à jour le JDK des agents de build et de l'image d'exécution. La plateforme peut
  interdire un JDK non patché au build, par exemple `<requireJavaVersion><version>[25.0.5,)</version></requireJavaVersion>`.

## Récapitulatif

| Origine | Où corriger | Modification |
|---|---|---|
| Spring Boot | `<parent>` de la plateforme | 1 ligne |
| Librairie gérée par Spring Boot | propriété `xxx.version` de la plateforme | 1 ligne + règle Enforcer |
| Librairie gérée par la plateforme | propriété de la plateforme | 1 ligne |
| Transitive non gérée | `dependencyManagement` de la plateforme | 1 bloc + règle Enforcer |
| Starter interne | `bank-starters` puis `bank-starters.version` | 2 releases |
| Correctif uniquement commercial | contournement, support ou version majeure | décision unique |
| JDK | agents et images | hors Maven |
