# bank-starters — starters internes

Starters Spring Boot propres à la banque, livrés par leurs propres tickets et avec leur propre cycle de release.
Ils héritent de `bank-platform-parent`, comme n'importe quelle application. La plateforme gère leur version pour
les applications via la propriété `bank-starters.version`.

| Starter | Rôle | Désactivation |
|---|---|---|
| `bank-audit-spring-boot-starter` | Trace d'audit des requêtes HTTP (méthode, URI, statut, durée) avec identifiant de corrélation (`X-Correlation-Id`, configurable) | `bank.audit.enabled=false` |

Conventions (documentation Spring Boot « Creating Your Own Auto-configuration ») :
- nom `<nom>-spring-boot-starter`, jamais préfixé par `spring-boot` ;
- auto-configuration déclarée dans `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` ;
- activation conditionnelle (`@ConditionalOnWebApplication`, `@ConditionalOnProperty`).

## Construire

Prérequis : `bank-platform-parent` 1.0.0 disponible (Artifactory ou dépôt local, voir le README de `bank-platform`).

```bash
mvn clean install                         # build + tests, jar des sources et SBOM publiés avec le starter
mvn -B release:prepare release:perform    # release (CI)
```

**À adapter :** URL du dépôt Git dans la section `<scm>` de `pom.xml`.

## Publier un correctif

1. Publier `bank-starters` (ex. 1.0.1).
2. Dans `bank-platform`, mettre `bank-starters.version` à 1.0.1 et publier un patch de la plateforme.
3. Les applications montent la version de leur `<parent>`.
