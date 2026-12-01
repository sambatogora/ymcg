# Plateforme Maven : parents Spring Boot

Centralise les versions de Spring Boot, Java, Spring Cloud et des bibliothèques
communes pour tous les projets, et sert de support à la migration
Spring Boot 1.5 → 2.7 → 3.0 → 3.5.

## Contenu

| Dossier | Artefact | Spring Boot | Java | Spring Cloud | springdoc |
|---|---|---|---|---|---|
| `platform-parent-2.7/` | `platform-parent:2.7.0` | 2.7.18 | 11 | 2021.0.9 | `springdoc-openapi-ui` 1.8.0 |
| `platform-parent-3.0/` | `platform-parent:3.0.0` | 3.0.13 | 17 | 2022.0.5 | `springdoc-openapi-starter-webmvc-ui` 2.0.4 |
| `platform-parent-3.5/` | `platform-parent:3.5.0` | 3.5.16 | 17 | 2025.0.3 | `springdoc-openapi-starter-webmvc-ui` 2.8.17 |
| `exemple-integration/` | projet de référence | via le parent | via le parent | | |

Les trois parents ont le même `groupId:artifactId`
(`com.monentreprise.platform:platform-parent`) et des versions différentes :
ils cohabitent dans Nexus, et chaque projet choisit sa ligne.
Dans Git, on peut garder ces trois dossiers ou en faire trois branches
(`release/2.7`, `release/3.0`, `release/3.5`) d'un même dépôt.

Spring Boot 3.5 est hors support OSS depuis le 30/06/2026 : prévoir une ligne
`platform-parent-4.x` (Spring Boot 4.0 / 4.1), ou un support commercial.

## Ce que fournit chaque parent

- **Java** : une seule propriété, `java.version`, dont découlent
  `maven.compiler.source`, `maven.compiler.target` et `maven.compiler.release`.
- **Versions** (`dependencyManagement`) : Spring Boot, Spring Cloud, springdoc,
  MapStruct, et vos bibliothèques internes (emplacement commenté).
- **Plugins prêts à l'emploi** (`pluginManagement`) : `spring-boot-maven-plugin`
  avec `build-info`, JaCoCo.
- **Garde-fous actifs partout** (`maven-enforcer-plugin`) : Maven ≥ 3.6.3,
  JDK ≥ version cible, pas de dépendance déclarée deux fois, Log4j 1.x interdit.
  En 3.x : les API `javax.servlet`, `javax.validation`, `javax.persistence`
  sont aussi interdites.
- **Profil `migration`** : `mvn spring-boot:run -Pmigration` ajoute
  `spring-boot-properties-migrator`, qui signale au démarrage les propriétés
  renommées ou supprimées.

## Construire et valider

```bash
# 1. Installer le parent dans le dépôt local
cd platform-parent-2.7 && mvn clean install

# 2. Valider le parent avec le projet d'intégration
cd ../exemple-integration && mvn clean verify
```

Les tests de `exemple-integration` vérifient que le parent tient ses promesses :

| Test | Vérifie |
|---|---|
| `PlatformParentTest` | La version de Spring Boot correspond à la ligne du parent (2.7.0 → Boot 2.7.x) |
| `PlatformParentTest` | Le bytecode cible bien la version Java du parent (Java 11 → version de classe 55, 17 → 61) |
| `ProduitControllerTest` | Web, Bean Validation, MapStruct, springdoc (`/v3/api-docs`) et `build-info` (`/actuator/info`) |

À lancer à chaque modification d'un parent, avant `mvn clean deploy`
(idéalement dans la CI du parent).

## Utiliser le parent dans un projet

```xml
<parent>
    <groupId>com.monentreprise.platform</groupId>
    <artifactId>platform-parent</artifactId>
    <version>2.7.0</version>
    <relativePath/>
</parent>
```

Puis supprimer du projet :
- `<java.version>`, `<maven.compiler.source>`, `<maven.compiler.target>` ;
- toute `<version>` sur les starters Spring Boot et les bibliothèques gérées
  par le parent ;
- toute configuration de plugin déjà fournie par le parent.

`exemple-integration/pom.xml` sert de modèle.

## Version Java : source, target, release

| Propriété | Rôle |
|---|---|
| `java.version` | La seule valeur à modifier |
| `maven.compiler.source` | Niveau de langage accepté par le compilateur |
| `maven.compiler.target` | Version du bytecode produit |
| `maven.compiler.release` | Remplace source + target sur un JDK 9+, et vérifie en plus que le code n'utilise que l'API de cette version de Java. C'est elle qui est appliquée. |

L'enforcer bloque le build si le JDK utilisé est plus ancien que
`java.version`.

**Exception Java 8, sur la ligne 2.7 uniquement** : un projet qui doit rester
en Java 8 le temps du palier surcharge, dans son propre pom :

```xml
<properties>
    <java.version>1.8</java.version>
    <maven.compiler.release>8</maven.compiler.release>
</properties>
```

Il doit alors être compilé avec un JDK 11 ou plus. Notez que `release`
attend `8`, pas `1.8`. Spring Boot 3 exige Java 17 : l'exception disparaît
dès la ligne 3.0.

## Migrer l'exemple (ou un projet) d'un palier au suivant

### 2.7 → 3.0

1. `pom.xml` : version du parent `2.7.0` → `3.0.0`.
2. `pom.xml` : `springdoc-openapi-ui` → `springdoc-openapi-starter-webmvc-ui`.
3. Code : `javax.validation.*` → `jakarta.validation.*`
   (dans l'exemple : `ProduitDto` et `ProduitController`).
4. `mvn clean verify` : `PlatformParentTest` attend alors Boot 3.0.x et une
   version de classe 61 (Java 17).

Pour le code d'un vrai projet, OpenRewrite fait l'essentiel du travail
(javax → jakarta, Spring Security 6, propriétés renommées…) :

```bash
mvn -U org.openrewrite.maven:rewrite-maven-plugin:run \
  -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-spring:RELEASE \
  -Drewrite.activeRecipes=org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_0
```

Utiliser `rewrite-maven-plugin:dryRun` pour voir le diff sans rien modifier.
Relire le diff du `pom.xml` : c'est le parent qui porte la version de Boot.

### 3.0 → 3.5

1. `pom.xml` : version du parent `3.0.0` → `3.5.0`.
2. Recette OpenRewrite `org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_5`.
3. `mvn clean verify`.

### 1.5 → 2.7 (avant tout le reste)

Recette `org.openrewrite.java.spring.boot2.UpgradeSpringBoot_2_7`, puis
brancher le projet sur `platform-parent:2.7.0`.

## Publier sur Nexus

Adapter les URL de `distributionManagement` dans chaque parent, puis dans
`~/.m2/settings.xml` (développeurs et CI) :

```xml
<settings>
  <servers>
    <server>
      <id>nexus-releases</id>
      <username>${env.NEXUS_USER}</username>
      <password>${env.NEXUS_PASSWORD}</password>
    </server>
    <server>
      <id>nexus-snapshots</id>
      <username>${env.NEXUS_USER}</username>
      <password>${env.NEXUS_PASSWORD}</password>
    </server>
  </servers>
  <!-- Pour que les projets trouvent platform-parent : Maven résout le parent
       avant de le lire, donc le dépôt se déclare ici, pas dans le parent. -->
  <mirrors>
    <mirror>
      <id>nexus</id>
      <mirrorOf>*</mirrorOf>
      <url>https://nexus.monentreprise.com/repository/maven-public/</url>
    </mirror>
  </mirrors>
</settings>
```

Règle de version : un correctif dans une ligne (ex. nouvelle version d'une
lib) donne `2.7.1`, `2.7.2`… Les projets montent à leur rythme, jamais de
SNAPSHOT ni de plage de versions dans un `<parent>`.
