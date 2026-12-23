**Objet : Implémentation du monitoring des API critiques (Spring Boot 1.5, Java 8)**

Salut,

Ce message décrit précisément ce que tu dois implémenter. Le code de référence est dans le commentaire Jira « Implementation examples (Spring Boot 1.5) ». Copie les classes telles quelles et adapte uniquement trois choses :

- le nom du package ;
- les requêtes de vérification ;
- les annotations, selon ma liste.

Pour tout autre écart par rapport à ce texte, demande-moi avant.

**1. Entrée : ma liste des API critiques**

Je te fournis un tableau qui indique, pour chaque API critique :

- l'application ;
- la méthode HTTP ;
- la route ;
- le nom à utiliser dans le health check ;
- la requête de vérification.

Toute API absente de ce tableau est standard. Tu n'ajoutes et ne retires aucune API critique sans mon accord.

**2. Livrables**

- `pom.xml` : `spring-boot-starter-actuator`, `spring-boot-starter-aop` (dépendances)
- `application.properties` : configuration (section 3.1)
- `RequestLogFilter` : une ligne de log par requête HTTP, pour toutes les API
- `@LogInOut` + `LogInOutAspect` : logs entrée/sortie et marquage des API critiques
- `CriticalHealthIndicator` : health check de toutes les API critiques dans `/health`
- Tests unitaires de `CriticalHealthIndicator` (section 5)

**3. Détail par composant**

**3.1 Properties (à reprendre telles quelles)**

```properties
spring.application.name=<nom-application>
management.port=8081
management.address=127.0.0.1
management.security.enabled=false
logging.file=/var/log/<nom-application>/<nom-application>.log
logging.pattern.level=%5p [%X{requestId}]
management.health.critical.enabled=true
management.health.critical.timeout-ms=3000
management.health.critical.apis=<noms du tableau, séparés par des virgules>
endpoints.health.time-to-live=30000
```

- **Commentaires :** dans un fichier `.properties`, un commentaire doit être sur sa propre ligne, jamais à la fin d'une valeur.
- **`management.security.enabled=false`** n'est acceptable que parce que `management.address=127.0.0.1` limite l'accès au serveur lui-même. Ne change jamais l'un sans l'autre.

**3.2 `RequestLogFilter`**

- **Type :** `@Component`, hérite de `OncePerRequestFilter`, `@Order(Ordered.HIGHEST_PRECEDENCE)`. Il s'applique à toutes les URL et s'exécute en tout premier.
- **Comportement exact, dans l'ordre :**
  1. Il lit le header `X-Request-Id`. Il ne garde la valeur que si elle respecte `[A-Za-z0-9-]{1,64}`, sinon il génère un UUID.
  2. Il met cette valeur dans le MDC (`requestId`) et dans le header `X-Request-Id` de la réponse.
  3. Après la requête, il écrit une ligne INFO sur le logger `support.http`, au format exact :
     `HTTP <MÉTHODE> <route> criticality=<critical|standard> status=<code> durationMs=<durée>`
  4. **`route`** est le modèle Spring, par exemple `/api/commandes/{id}`. Si aucun contrôleur ne correspond (404), c'est l'URI réelle.
  5. **`status`** vaut 500 si une exception non gérée remonte.
  6. **`criticality`** vaut `critical` si la requête est passée par une méthode `@LogInOut(critical = true)`, sinon `standard`.
  7. Il retire `requestId` du MDC à la fin de la requête.
- **Interdits :**
  - **Format et nom du logger :** ne modifie ni le format de la ligne ni le nom du logger. Les requêtes Kibana découpent cette ligne mot à mot, et le moindre changement casse les alertes.
  - **Contenu de la requête :** n'ajoute ni body, ni paramètres, ni données utilisateur dans cette ligne.

**3.3 `@LogInOut` et `LogInOutAspect`**

- **Annotation :** se place sur une méthode uniquement. Paramètre optionnel `critical`, à `false` par défaut.
- **Ordre :** l'aspect est en `@Order(Ordered.HIGHEST_PRECEDENCE)`. Il s'exécute donc avant `@Cacheable` et `@Transactional`, et logue même quand la réponse vient du cache. Ne touche pas à `@EnableCaching`.
- **Lignes produites** sur le logger `support.inout` :
  - `IN  <Classe>.<méthode> criticality=<…> args=[…]`
  - `OUT <Classe>.<méthode> criticality=<…> durationMs=<…> result=<…>`
  - `ERR <Classe>.<méthode> criticality=<…> durationMs=<…> error=<exception>`, en WARN. L'exception est ensuite relancée telle quelle, elle n'est jamais avalée.
- **Résumé des valeurs loguées :**
  - une collection donne sa taille et son premier élément ;
  - une map donne sa taille ;
  - un `byte[]` donne sa longueur ;
  - les autres valeurs donnent leur `toString()`, coupé à 500 caractères ;
  - un `toString()` qui plante donne `(not printable: …)`, sans casser l'appel.
- **Marquage :** avec `critical = true`, l'aspect pose l'attribut de requête `support.critical`, que le filtre lit. Il le fait même si le logger `support.inout` est coupé. Hors requête HTTP (batch, scheduler), rien n'est marqué.

Règles de placement :

- **R1.** Pour chaque route de ma liste, mets `@LogInOut(critical = true)` sur **une seule** méthode : celle du contrôleur, ou la première méthode de service que la route appelle à chaque fois.
- **R2.** La méthode doit être `public`, non `final`, non `static`, et appelée depuis un autre bean. Un appel `this.methode()` ou une méthode `private` n'est pas intercepté : rien n'est logué ni marqué.
- **R3.** La méthode doit s'exécuter dans le thread de la requête. Une méthode lancée en `@Async` ou dans un executor ne marque pas la requête.
- **R4.** Jamais sur une méthode qui reçoit ou retourne un mot de passe, un token ou des données personnelles : arguments et résultat sont logués. Si un DTO contient ce type de données, son `toString()` doit les masquer, sinon pas d'annotation.
- **R5.** `@LogInOut` sans paramètre (standard) est autorisé pour le debug, avec modération, car chaque appel produit deux lignes.
- **R6. Limite connue et acceptée :** si la requête échoue avant d'atteindre la méthode annotée (400 sur un body invalide, 401/403 de sécurité), la ligne HTTP indique `standard`.

**3.4 `CriticalHealthIndicator`**

- **Nom de classe :** garde exactement `CriticalHealthIndicator`. C'est ce nom qui produit la clé `critical` dans `/health`.
- **Une ligne par API de ma liste** dans le constructeur :
  `all.put("<nom du tableau>", () -> <requête du tableau>);`
- **La requête de vérification doit :**
  - être en lecture seule ;
  - rester légère : un count ou un top N, jamais un export ;
  - appeler directement un repository : jamais une méthode `@Cacheable` (le cache masquerait une panne de la base), ni une méthode annotée `@LogInOut` (logs inutiles toutes les 30 s).
- **Exécution :** les vérifications tournent en parallèle, avec un timeout global (`timeout-ms`, 3000 ms). Pour chaque API, le résultat contient :
  - `status` : `UP` ou `DOWN` ;
  - `foundData` ;
  - `durationMs` ;
  - `error`, en cas de problème : nom de la classe d'exception uniquement, la stack trace part dans les logs en WARN.
- **Règle DOWN :** une API passe DOWN en cas d'exception, de timeout ou d'absence de données (`null`, liste vide, 0, `Optional` vide, `false`). Si une API peut légitimement renvoyer zéro donnée, préviens-moi : on choisira une autre requête.
- **Conséquence voulue :** l'entrée `critical` passe DOWN dès qu'une API est DOWN, donc `/health` passe DOWN et renvoie 503.
- **Lecture :** `curl -s http://127.0.0.1:8081/health | jq '.critical'`. Il n'existe pas d'URL `/health/critical` en Spring Boot 1.5.

**3.5 Sécurité**

Le port 8081 ne doit jamais être exposé publiquement. Son ouverture au serveur de monitoring se décidera plus tard avec les ops (firewall) : ne fais rien de ton côté sur ce point.

**4. Hors de ton périmètre**

- **SLO :** je les fixe avec le métier.
- **Règles d'alerte, Heartbeat, dashboards Kibana :** équipe monitoring.
- **Centralisation des logs (Filebeat) :** autre épique.

**5. Tests**

- **Tests unitaires de `CriticalHealthIndicator`** (JUnit 4 + Mockito, repositories mockés). Quatre cas :
  1. données présentes : UP ;
  2. données vides : DOWN, avec `foundData=false` ;
  3. exception : DOWN, avec `error` qui contient le nom de l'exception ;
  4. repository bloqué au-delà du timeout : DOWN, avec « no response within … ms ».
- **Recette en environnement de test.** Joue trois scénarios :
  1. base de données arrêtée ;
  2. base bloquée par une règle iptables ;
  3. données de référence vides.

  Pour chacun, vérifie :
  - que l'API concernée passe en DOWN dans `/health` ;
  - que les lignes ERR ou OUT attendues apparaissent ;
  - qu'on retrouve toutes les lignes de la requête dans Kibana avec son `requestId`.
- **Vérifie aussi :** une route critique donne `criticality=critical` dans les lignes IN, OUT et HTTP. Une autre route donne `criticality=standard`.

Le résultat attendu de chaque étape (lignes de log, JSON, codes HTTP) est dans le commentaire Jira, rubrique « Expected result » de chaque step. Ta recette doit obtenir les mêmes formats.

**6. Definition of Done**

- [ ] Les properties sont identiques à la section 3.1.
- [ ] La ligne HTTP apparaît pour chaque requête, au format exact.
- [ ] Chaque route de ma liste a une seule méthode `@LogInOut(critical = true)`, conforme aux règles R1 à R4.
- [ ] Chaque API de ma liste a sa ligne dans `CriticalHealthIndicator`, et `/health` affiche l'entrée `critical`.
- [ ] Les 4 tests unitaires passent.
- [ ] La recette est faite, avec des captures jointes au ticket.
- [ ] Aucune donnée sensible n'apparaît dans les logs.
- [ ] Syntaxe Java 8 uniquement : pas de `var`, ni de `List.of`.

Si un point n'est pas clair ou ne colle pas à ton code, demande-moi avant d'adapter.

Merci !



.........................


**Objet : Implémentation du monitoring des API critiques (Spring Boot 1.5, Java 8)**

Salut,

Ce message décrit précisément ce que tu dois implémenter. Le code de référence est dans le commentaire Jira « Implementation examples (Spring Boot 1.5) ». Copie les classes telles quelles et adapte uniquement trois choses :

- le nom du package ;
- les requêtes de vérification ;
- les annotations, selon ma liste.

Pour tout autre écart par rapport à ce texte, demande-moi avant.

**Principe : un filtre HTTP et une annotation, qui se complètent.**

- **`RequestLogFilter`** écrit une ligne par requête HTTP pour **toutes** les API (route, statut, durée), sans rien coder par API. Ces lignes servent aux SLO et aux alertes.
- **`@LogInOut`** trace ce qui se passe **dans** une méthode annotée (entrées, sortie, exception). Avec `critical = true`, elle marque aussi la requête comme critique dans la ligne HTTP.
- **`CriticalHealthIndicator`** vérifie toutes les API critiques dans `/health`, sous l'entrée `critical`.

**1. Entrée : ma liste des API critiques**

Je te fournis un tableau qui indique, pour chaque API critique :

- l'application ;
- la méthode HTTP ;
- la route ;
- la méthode à annoter ;
- le nom à utiliser dans le health check ;
- la requête de vérification.

Toute API absente de ce tableau est standard. Tu n'ajoutes et ne retires aucune API critique sans mon accord.

**2. Livrables**

- `pom.xml` : `spring-boot-starter-actuator`, `spring-boot-starter-aop` (dépendances)
- `application.properties` : configuration (section 3.1)
- `RequestLogFilter` : une ligne de log par requête HTTP, pour toutes les API
- `@LogInOut` + `LogInOutAspect` : logs entrée/sortie et marquage des API critiques
- `CriticalHealthIndicator` : health check de toutes les API critiques dans `/health`
- Tests unitaires de `CriticalHealthIndicator` (section 5)

**3. Détail par composant**

**3.1 Properties (à reprendre telles quelles)**

```properties
spring.application.name=<nom-application>
management.port=8081
management.address=127.0.0.1
management.security.enabled=false
logging.file=/var/log/<nom-application>/<nom-application>.log
logging.pattern.level=%5p [%X{requestId}]
management.health.critical.enabled=true
management.health.critical.timeout-ms=3000
management.health.critical.apis=<noms du tableau, séparés par des virgules>
endpoints.health.time-to-live=30000
```

- **Commentaires :** dans un fichier `.properties`, un commentaire doit être sur sa propre ligne, jamais à la fin d'une valeur.
- **`management.security.enabled=false`** n'est acceptable que parce que `management.address=127.0.0.1` limite l'accès au serveur lui-même. Ne change jamais l'un sans l'autre.

**3.2 `RequestLogFilter`**

- **Type :** `@Component`, hérite de `OncePerRequestFilter`, `@Order(Ordered.HIGHEST_PRECEDENCE)`. Il s'applique à toutes les URL et s'exécute en tout premier.
- **Comportement exact, dans l'ordre :**
  1. Il lit le header `X-Request-Id`. Il ne garde la valeur que si elle respecte `[A-Za-z0-9-]{1,64}`, sinon il génère un UUID.
  2. Il met cette valeur dans le MDC (`requestId`) et dans le header `X-Request-Id` de la réponse.
  3. Après la requête, il écrit une ligne INFO sur le logger `support.http`, au format exact :
     `HTTP <MÉTHODE> <route> criticality=<critical|standard> status=<code> durationMs=<durée>`
  4. **`route`** est le modèle Spring, par exemple `/api/commandes/{id}`. Si aucun contrôleur ne correspond (404), c'est l'URI réelle.
  5. **`status`** vaut 500 si une exception non gérée remonte.
  6. **`criticality`** vaut `critical` si la requête est passée par une méthode `@LogInOut(critical = true)`, sinon `standard`.
  7. Il retire `requestId` du MDC à la fin de la requête.
- **Interdits :**
  - **Format et nom du logger :** ne modifie ni le format de la ligne ni le nom du logger. Les requêtes Kibana découpent cette ligne mot à mot, et le moindre changement casse les alertes.
  - **Contenu de la requête :** n'ajoute ni body, ni paramètres, ni données utilisateur dans cette ligne.

**3.3 `@LogInOut` et `LogInOutAspect`**

- **Annotation :** se place sur une méthode uniquement. Paramètre optionnel `critical`, à `false` par défaut.
- **Ordre :** l'aspect est en `@Order(Ordered.HIGHEST_PRECEDENCE)`. Il s'exécute donc avant `@Cacheable` et `@Transactional`, et logue même quand la réponse vient du cache. Ne touche pas à `@EnableCaching`.
- **Lignes produites** sur le logger `support.inout`, au format exact :
  - `IN  <Classe>.<méthode> criticality=<critical|standard> args=[…]`
  - `OUT <Classe>.<méthode> criticality=<critical|standard> durationMs=<durée> result=<…>`
  - `ERR <Classe>.<méthode> criticality=<critical|standard> durationMs=<durée> error=<exception>`, en WARN. L'exception est ensuite relancée telle quelle, elle n'est jamais avalée.
- **`requestId` :** l'aspect réutilise celui du filtre. Hors requête HTTP (batch, scheduler), il en crée un pour la durée de l'appel. Toutes les lignes d'une requête portent donc le même identifiant.
- **Marquage :** avec `critical = true`, l'aspect pose l'attribut de requête `support.critical`, que le filtre lit. Il le fait même si le logger `support.inout` est coupé. Hors requête HTTP, rien n'est marqué.
- **Résumé des valeurs loguées :**
  - une collection donne sa taille et son premier élément ;
  - une map donne sa taille ;
  - un `byte[]` donne sa longueur ;
  - les autres valeurs donnent leur `toString()`, coupé à 500 caractères ;
  - un `toString()` qui plante donne `(not printable: …)`, sans casser l'appel.

Règles de placement :

- **R1.** Pour chaque route de ma liste, mets `@LogInOut(critical = true)` sur **la méthode indiquée dans le tableau**, et sur elle seule.
- **R2.** La méthode doit être `public`, non `final`, non `static`, et appelée depuis un autre bean. Un appel `this.methode()` ou une méthode `private` n'est ni tracé ni marqué.
- **R3.** La méthode doit s'exécuter dans le thread de la requête. Une méthode lancée en `@Async` ou dans un executor ne marque pas la requête et reçoit son propre `requestId`.
- **R4.** Jamais sur une méthode qui reçoit ou retourne un mot de passe, un token ou des données personnelles : arguments et résultat sont logués. Si un DTO contient ce type de données, son `toString()` doit les masquer, sinon pas d'annotation.
- **R5.** `@LogInOut` sans paramètre (standard) est autorisé pour le debug, avec modération, car chaque appel produit deux lignes.
- **R6. Limite connue et acceptée :** si la requête échoue avant d'atteindre la méthode annotée (400 sur un body invalide, 401/403 de sécurité), la ligne HTTP indique `standard`.

**3.4 `CriticalHealthIndicator`**

- **Nom de classe :** garde exactement `CriticalHealthIndicator`. C'est ce nom qui produit la clé `critical` dans `/health`.
- **Une ligne par API de ma liste** dans le constructeur :
  `all.put("<nom du tableau>", () -> <requête du tableau>);`
- **La requête de vérification doit :**
  - être en lecture seule ;
  - rester légère : un count ou un top N, jamais un export ;
  - appeler directement un repository : jamais une méthode `@Cacheable` (le cache masquerait une panne de la base), ni une méthode annotée `@LogInOut` (logs inutiles toutes les 30 s).
- **Exécution :** les vérifications tournent en parallèle, avec un timeout global (`timeout-ms`, 3000 ms). Pour chaque API, le résultat contient :
  - `status` : `UP` ou `DOWN` ;
  - `foundData` ;
  - `durationMs` ;
  - `error`, en cas de problème : nom de la classe d'exception uniquement, la stack trace part dans les logs en WARN.
- **Règle DOWN :** une API passe DOWN en cas d'exception, de timeout ou d'absence de données (`null`, liste vide, 0, `Optional` vide, `false`). Si une API peut légitimement renvoyer zéro donnée, préviens-moi : on choisira une autre requête.
- **Conséquence voulue :** l'entrée `critical` passe DOWN dès qu'une API est DOWN, donc `/health` passe DOWN et renvoie 503.
- **Lecture :** `curl -s http://127.0.0.1:8081/health | jq '.critical'`. Il n'existe pas d'URL `/health/critical` en Spring Boot 1.5.

**3.5 Sécurité**

Le port 8081 ne doit jamais être exposé publiquement. Son ouverture au serveur de monitoring se décidera plus tard avec les ops (firewall) : ne fais rien de ton côté sur ce point.

**4. Hors de ton périmètre**

- **SLO :** je les fixe avec le métier.
- **Règles d'alerte, Heartbeat, dashboards Kibana :** équipe monitoring.
- **Centralisation des logs (Filebeat) :** autre épique.

**5. Tests**

- **Tests unitaires de `CriticalHealthIndicator`** (JUnit 4 + Mockito, repositories mockés). Quatre cas :
  1. données présentes : UP ;
  2. données vides : DOWN, avec `foundData=false` ;
  3. exception : DOWN, avec `error` qui contient le nom de l'exception ;
  4. repository bloqué au-delà du timeout : DOWN, avec « no response within … ms ».
- **Recette en environnement de test.** Joue trois scénarios :
  1. base de données arrêtée ;
  2. base bloquée par une règle iptables ;
  3. données de référence vides.

  Pour chacun, vérifie :
  - que l'API concernée passe en DOWN dans `/health` ;
  - qu'un appel à l'API produit les lignes ERR ou OUT et HTTP attendues ;
  - qu'on retrouve toutes les lignes de la requête dans Kibana avec son `requestId`.
- **Vérifie aussi :** une route critique donne `criticality=critical` dans les lignes IN, OUT et HTTP. Une autre route donne `criticality=standard`.

Le résultat attendu de chaque étape (lignes de log, JSON, codes HTTP) est dans le commentaire Jira, rubrique « Expected result » de chaque step. Ta recette doit obtenir les mêmes formats.

**6. Definition of Done**

- [ ] Les properties sont identiques à la section 3.1.
- [ ] La ligne HTTP apparaît pour chaque requête, au format exact.
- [ ] Chaque méthode de mon tableau porte `@LogInOut(critical = true)`, conformément aux règles R1 à R4.
- [ ] Les lignes IN, OUT et ERR apparaissent au format exact, avec le même `requestId` que la ligne HTTP.
- [ ] Chaque API de ma liste a sa ligne dans `CriticalHealthIndicator`, et `/health` affiche l'entrée `critical`.
- [ ] Les 4 tests unitaires passent.
- [ ] La recette est faite, avec des captures jointes au ticket.
- [ ] Aucune donnée sensible n'apparaît dans les logs.
- [ ] Syntaxe Java 8 uniquement : pas de `var`, ni de `List.of`.

Si un point n'est pas clair ou ne colle pas à ton code, demande-moi avant d'adapter.

Merci !



......................

# Implementation examples (Spring Boot 1.5, Java 8)

Spring Boot 1.5 has no Actuator health groups and no Micrometer, so the examples below use plain Spring classes and the Spring Boot 1.5 property names. Replace `com.example.support`, the application name, the routes and the example values with yours.

**Approach: an HTTP filter and an annotation, which complement each other.**

- `RequestLogFilter` writes one line per HTTP request for **every** API (route, status, duration), with no code per API. These lines feed the SLOs and the alerts.
- `@LogInOut` traces what happens **inside** an annotated method (inputs, output, exception). `@LogInOut(critical = true)` also marks the request as critical in the HTTP line.
- `CriticalHealthIndicator` checks all the critical APIs in `/health`, entry `critical`.

**Steps 1 and 2 are done by the tech lead.** The developer receives the list of critical APIs (step 2 table) and starts at step 3.

---

## Step 1 – API inventory (tech lead)

List the method and route of every API of an application (Actuator `/mappings`, from the server):

```bash
curl -s http://127.0.0.1:8081/mappings \
| jq -r 'to_entries[]
  | select(.value.bean == "requestMappingHandlerMapping")
  | .key | capture("^\\{\\[(?<route>[^\\]]*)\\](,methods=\\[(?<method>[^\\]]*)\\])?")
  | "\(.method // "ANY")\t\(.route)"' \
| grep -v '/error' | sort
```

**Expected result:** every route of the application, one per line (Actuator endpoints and `/error` excluded):

```
GET     /api/commandes/{id}
GET     /api/factures/{id}
GET     /api/referentiels/pays
POST    /api/commandes
```

Inventory sheet, one row per endpoint:

| Application | Method | Route | Business procedure | Calls/day | Class | Reason | Owner |
|---|---|---|---|---|---|---|---|
| app-commandes | GET | /api/commandes/{id} | Order tracking | (step 6) | Critical | Blocks order follow-up, no workaround | Team A |
| app-commandes | GET | /api/referentiels/pays | Country list | (step 6) | Standard | Workaround exists | Team A |

## Step 2 – List of critical APIs (tech lead, input for the developer)

The tech lead classifies each API as critical or standard and gives the developer this table:

| Application | Method | Route | Method to annotate | Name in `/health` critical | Read-only check (never a `@Cacheable` method) |
|---|---|---|---|---|---|
| app-commandes | GET | /api/commandes/{id} | `CommandeService.parId` | commandes | `commandeRepository.countByStatut("ACTIVE")` |
| app-commandes | GET | /api/factures/{id} | `FactureService.parId` | factures | `factureRepository.findTop10ByOrderByDateCreationDesc()` |

The developer uses it in step 4 (`@LogInOut(critical = true)` on the method to annotate) and step 5 (one line per API in `CriticalHealthIndicator`, names in `management.health.critical.apis`). APIs that are not in the table are standard: the filter of step 3 covers them with no extra work.

The monitoring team does not need the list: it filters the logs on `criticality=critical`.

**Expected result:** the table above, filled for each application and attached to the ticket. Every row has a method to annotate, a name for `/health` and a read-only check, and no route appears twice.

## Step 3 – Setup and HTTP filter (all APIs, no change in the controllers)

`pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

`application.properties`:

```properties
spring.application.name=app-commandes

# Actuator on its own port, reachable from the server only (SSH)
management.port=8081
management.address=127.0.0.1
management.security.enabled=false

# Logs: requestId in every line
logging.file=/var/log/app-commandes/app-commandes.log
logging.pattern.level=%5p [%X{requestId}]
```

Add this filter: one log line per HTTP request for every API, and a `requestId` shared by all the log lines of the request. The line says `criticality=critical` when the request went through a method annotated `@LogInOut(critical = true)` (step 4), otherwise `criticality=standard`.

```java
package com.example.support;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

/**
 * One log line per HTTP request, for every API, with no change in the controllers.
 * Each line says if the API is critical: set by @LogInOut(critical = true) during the request.
 * Also puts a requestId in the MDC so that all the log lines of a request can be found together.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLogFilter extends OncePerRequestFilter {

    private static final Logger LOG = LoggerFactory.getLogger("support.http");
    private static final String HEADER = "X-Request-Id";
    private static final Pattern SAFE_ID = Pattern.compile("[A-Za-z0-9-]{1,64}"); // avoids log injection

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestId = request.getHeader(HEADER);
        if (requestId == null || !SAFE_ID.matcher(requestId).matches()) {
            requestId = UUID.randomUUID().toString();
        }
        MDC.put(LogInOutAspect.REQUEST_ID, requestId);
        response.setHeader(HEADER, requestId);

        long start = System.currentTimeMillis();
        int status = 500; // kept if an exception escapes the controller
        try {
            chain.doFilter(request, response);
            status = response.getStatus();
        } finally {
            Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
            String route = pattern != null ? pattern.toString() : request.getRequestURI();
            boolean critical = Boolean.TRUE.equals(request.getAttribute(LogInOutAspect.CRITICAL_ATTRIBUTE));
            String criticality = critical ? "critical" : "standard";
            LOG.info("HTTP {} {} criticality={} status={} durationMs={}", request.getMethod(), route,
                    criticality, status, System.currentTimeMillis() - start);
            MDC.remove(LogInOutAspect.REQUEST_ID);
        }
    }
}
```

**Expected result:**

1. At startup, the application listens on two ports:

```
INFO [] 2817 --- [main] s.b.c.e.t.TomcatEmbeddedServletContainer : Tomcat started on port(s): 8080 (http)
INFO [] 2817 --- [main] s.b.c.e.t.TomcatEmbeddedServletContainer : Tomcat started on port(s): 8081 (http)
```

2. One HTTP line per request, for every API:

```
2026-12-23 10:15:02.114  INFO [5199bc3f-38e4-4078-b792-742fb5557a36] 2817 --- [nio-8080-exec-3] support.http : HTTP GET /api/commandes/{id} criticality=critical status=200 durationMs=12
2026-12-23 10:15:03.020  INFO [8a41e0c2-6b1f-4d7e-9c55-0f2b7d3e1a90] 2817 --- [nio-8080-exec-4] support.http : HTTP GET /api/referentiels/pays criticality=standard status=200 durationMs=5
2026-12-23 10:15:04.511  INFO [1815601d-af45-4791-b2cf-ecbc957a45fc] 2817 --- [nio-8080-exec-5] support.http : HTTP POST /api/commandes criticality=standard status=400 durationMs=3
```

3. Every response carries the `X-Request-Id` header, with the same value as in the HTTP line:

```
$ curl -i http://localhost:8080/api/referentiels/pays
HTTP/1.1 200
X-Request-Id: 8a41e0c2-6b1f-4d7e-9c55-0f2b7d3e1a90
Content-Type: application/json;charset=UTF-8
```

4. Actuator answers on the server only:

```
$ curl -s http://127.0.0.1:8081/health          # on the server
{"status":"UP", ...}
$ curl -s http://<host>:8081/health             # from another machine
curl: (7) Failed to connect to <host> port 8081: Connection refused
```

Until step 4 is done, every HTTP line says `criticality=standard`: this is normal.

## Step 4 – Trace methods with `@LogInOut`

Annotation:

```java
package com.example.support;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Logs the inputs, the output and the duration of the annotated method.
 * critical = true: the method serves a critical API ("criticality=critical" in its log lines).
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogInOut {

    /** Optional, false by default (standard API). */
    boolean critical() default false;
}
```

Aspect:

```java
package com.example.support;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE) // outermost: logs even when @Cacheable returns from the cache
public class LogInOutAspect {

    /** MDC key shared with RequestLogFilter. */
    public static final String REQUEST_ID = "requestId";
    /** Request attribute read by RequestLogFilter to write criticality=critical in the HTTP log line. */
    public static final String CRITICAL_ATTRIBUTE = "support.critical";

    // Dedicated logger: can be switched off at runtime (POST /loggers/support.inout)
    private static final Logger LOG = LoggerFactory.getLogger("support.inout");
    private static final int MAX_LENGTH = 500;

    @Around(value = "@annotation(logInOut)", argNames = "logInOut")
    public Object logInOut(ProceedingJoinPoint joinPoint, LogInOut logInOut) throws Throwable {
        if (logInOut.critical()) {
            markRequestAsCritical(); // done even when the logger is off
        }
        if (!LOG.isInfoEnabled()) {
            return joinPoint.proceed(); // logger off: no cost
        }
        // requestId: set by RequestLogFilter for an HTTP request, created here for a call outside HTTP (batch, scheduler)
        boolean newRequestId = MDC.get(REQUEST_ID) == null;
        if (newRequestId) {
            MDC.put(REQUEST_ID, UUID.randomUUID().toString());
        }
        String method = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();
        String criticality = logInOut.critical() ? "critical" : "standard";
        LOG.info("IN  {} criticality={} args={}", method, criticality, describeArgs(joinPoint.getArgs()));
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            LOG.info("OUT {} criticality={} durationMs={} result={}", method, criticality,
                    System.currentTimeMillis() - start, describe(result));
            return result;
        } catch (Throwable error) {
            LOG.warn("ERR {} criticality={} durationMs={} error={}", method, criticality,
                    System.currentTimeMillis() - start, error.toString());
            throw error;
        } finally {
            if (newRequestId) {
                MDC.remove(REQUEST_ID);
            }
        }
    }

    private static void markRequestAsCritical() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes != null) { // null outside an HTTP request (batch, scheduler)
            attributes.setAttribute(CRITICAL_ATTRIBUTE, Boolean.TRUE, RequestAttributes.SCOPE_REQUEST);
        }
    }

    private static String describeArgs(Object[] args) {
        StringBuilder text = new StringBuilder("[");
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                text.append(", ");
            }
            text.append(describe(args[i]));
        }
        return text.append("]").toString();
    }

    /** Short, safe description: logging must never break or slow down the business call. */
    private static String describe(Object value) {
        try {
            if (value == null) {
                return "null";
            }
            if (value instanceof Collection) {
                Collection<?> collection = (Collection<?>) value;
                String first = collection.isEmpty() ? "" : " first=" + shorten(String.valueOf(collection.iterator().next()));
                return value.getClass().getSimpleName() + "(size=" + collection.size() + ")" + first;
            }
            if (value instanceof Map) {
                return value.getClass().getSimpleName() + "(size=" + ((Map<?, ?>) value).size() + ")";
            }
            if (value instanceof byte[]) {
                return "byte[" + ((byte[]) value).length + "]";
            }
            return shorten(String.valueOf(value));
        } catch (RuntimeException e) {
            // e.g. LazyInitializationException in an entity toString()
            return "(not printable: " + e.getClass().getSimpleName() + ")";
        }
    }

    private static String shorten(String text) {
        return text.length() <= MAX_LENGTH ? text : text.substring(0, MAX_LENGTH) + "...";
    }
}
```

Usage: the `critical` parameter is optional. `@LogInOut(critical = true)` on the method of a critical API (step 2 table), `@LogInOut` alone (standard) anywhere else a trace is useful:

```java
@Service
public class CommandeService {

    @LogInOut(critical = true)
    @Cacheable(cacheNames = "commandes", key = "#statut")
    public List<CommandeDto> parStatut(String statut) {
        // ...
    }

    @LogInOut
    public List<PaysDto> listePays() {
        // ...
    }
}
```

**Expected result:**

Normal call: IN/OUT lines, then the HTTP line, all with the same `requestId`, the HTTP line marked critical:

```
INFO [5199bc3f-...] support.inout : IN  CommandeService.parStatut criticality=critical args=[ACTIVE]
INFO [5199bc3f-...] c.e.commandes.CommandeService : recherche des commandes ACTIVE
INFO [5199bc3f-...] support.inout : OUT CommandeService.parStatut criticality=critical durationMs=184 result=ArrayList(size=12) first=CommandeDto{id=1, ...}
INFO [5199bc3f-...] support.http  : HTTP GET /api/commandes criticality=critical status=200 durationMs=190
```

Same call a second time, answered by the cache (`durationMs` close to 0):

```
INFO [9d02b7e1-...] support.inout : IN  CommandeService.parStatut criticality=critical args=[ACTIVE]
INFO [9d02b7e1-...] support.inout : OUT CommandeService.parStatut criticality=critical durationMs=0 result=ArrayList(size=12) first=CommandeDto{id=1, ...}
INFO [9d02b7e1-...] support.http  : HTTP GET /api/commandes criticality=critical status=200 durationMs=3
```

Empty result:

```
INFO [4b6a90c3-...] support.inout : OUT CommandeService.parStatut criticality=critical durationMs=21 result=ArrayList(size=0)
```

Exception (logged, then rethrown unchanged):

```
WARN [a3f91d27-...] support.inout : ERR CommandeService.parStatut criticality=critical durationMs=31 error=org.springframework.transaction.CannotCreateTransactionException: Could not open JPA EntityManager for transaction; ...
INFO [a3f91d27-...] support.http  : HTTP GET /api/commandes criticality=critical status=500 durationMs=35
```

Call outside HTTP (batch, scheduler): the aspect creates its own `requestId`, there is no HTTP line:

```
INFO [34aac6ca-...] support.inout : IN  CommandeService.purge criticality=standard args=[]
INFO [34aac6ca-...] support.inout : OUT CommandeService.purge criticality=standard durationMs=850 result=120
```

With `org.springframework.cache` in TRACE (investigation only):

```
TRACE [5199bc3f-...] o.s.cache.interceptor.CacheInterceptor : No cache entry for key 'ACTIVE' in cache(s) [commandes]
TRACE [9d02b7e1-...] o.s.cache.interceptor.CacheInterceptor : Cache entry for key 'ACTIVE' found in cache 'commandes'
```

Kibana Discover, critical APIs only (KQL):

```
service.name : "app-commandes" and message : "criticality=critical"
```

Rules:

- `critical = true` on one method per critical route: the method given in the step 2 table (the service method the route always calls, or the controller method). It marks the whole HTTP request: the HTTP line of step 3 says `criticality=critical`.
- The method must be `public`, not `final`, not `static`, and called from another bean (Spring proxy): a call from the same class (`this.method()`) is neither traced nor marked.
- The method must run in the request thread. A method run in another thread (`@Async`, executor) does not mark the request and gets its own `requestId`.
- If the request fails before reaching the annotated method (for example a 400 on an invalid body, or a 401/403), the HTTP line says `standard`.
- Works with `@Cacheable` with no extra setting: the aspect runs before the cache (`@Order(Ordered.HIGHEST_PRECEDENCE)`, the cache advisor is `LOWEST_PRECEDENCE` by default), so IN/OUT are logged even when the result comes from the cache. To see HIT/MISS explicitly during an investigation, switch the Spring cache logs to TRACE for a few minutes, then back to INFO:
  `curl -X POST -H 'Content-Type: application/json' -d '{"configuredLevel":"TRACE"}' http://127.0.0.1:8081/loggers/org.springframework.cache`
- Do not put `@LogInOut` on a method that receives or returns passwords, tokens or personal data (arguments and result are logged).
- To stop the IN/OUT logs without redeploying (the HTTP lines and the critical marking stay): `curl -X POST -H 'Content-Type: application/json' -d '{"configuredLevel":"WARN"}' http://127.0.0.1:8081/loggers/support.inout`

## Step 5 – One HealthIndicator for all critical APIs (entry `critical` in `/health`)

One class lists every critical API (one line each). The checks run in parallel with a timeout in total, and the results are put in one map.

```java
package com.example.support;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import javax.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * One HealthIndicator for all critical APIs: entry "critical" in /health.
 * To monitor a new critical API: add one line in the constructor.
 */
@Component
@ConditionalOnProperty(prefix = "management.health.critical", name = "enabled", matchIfMissing = true)
public class CriticalHealthIndicator implements HealthIndicator {

    private static final Logger LOG = LoggerFactory.getLogger(CriticalHealthIndicator.class);

    private final Map<String, Callable<Object>> checks = new LinkedHashMap<>();
    private final long timeoutMs;
    private final ExecutorService executor;

    public CriticalHealthIndicator(CommandeRepository commandeRepository,
                                   FactureRepository factureRepository,
                                   @Value("${management.health.critical.timeout-ms:3000}") long timeoutMs,
                                   @Value("${management.health.critical.apis:}") String[] apis) {
        // API name in the JSON -> read-only call used by this API.
        // Never call a @Cacheable method here: the cache would hide a database failure.
        Map<String, Callable<Object>> all = new LinkedHashMap<>();
        all.put("commandes", () -> commandeRepository.countByStatut("ACTIVE"));
        all.put("factures", () -> factureRepository.findTop10ByOrderByDateCreationDesc());

        // management.health.critical.apis empty = every check
        List<String> enabled = Arrays.asList(apis);
        for (Map.Entry<String, Callable<Object>> entry : all.entrySet()) {
            if (enabled.isEmpty() || enabled.contains(entry.getKey())) {
                checks.put(entry.getKey(), entry.getValue());
            }
        }
        this.timeoutMs = timeoutMs;
        this.executor = Executors.newFixedThreadPool(Math.max(1, checks.size()), runnable -> {
            Thread thread = new Thread(runnable, "critical-health");
            thread.setDaemon(true);
            return thread;
        });
    }

    @Override
    public Health health() {
        // 1. Run every check in parallel, wait at most timeoutMs in total
        List<String> names = new ArrayList<>(checks.keySet());
        List<Callable<Map<String, Object>>> tasks = new ArrayList<>();
        for (String name : names) {
            Callable<Object> check = checks.get(name);
            tasks.add(() -> runCheck(name, check));
        }
        List<Future<Map<String, Object>>> futures;
        try {
            futures = executor.invokeAll(tasks, timeoutMs, TimeUnit.MILLISECONDS); // unfinished tasks are cancelled
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Health.unknown().withDetail("error", "interrupted").build();
        }

        // 2. Collect the results in a map: one entry per API
        Map<String, Map<String, Object>> results = new LinkedHashMap<>();
        boolean allUp = true;
        for (int i = 0; i < names.size(); i++) {
            Map<String, Object> api = result(names.get(i), futures.get(i));
            allUp = allUp && "UP".equals(api.get("status"));
            results.put(names.get(i), api);
        }

        // 3. Global status of the "critical" entry: DOWN if at least one API is DOWN
        Health.Builder builder = allUp ? Health.up() : Health.down();
        for (Map.Entry<String, Map<String, Object>> entry : results.entrySet()) {
            builder.withDetail(entry.getKey(), entry.getValue());
        }
        return builder.build();
    }

    private static Map<String, Object> runCheck(String name, Callable<Object> check) {
        long start = System.currentTimeMillis();
        Map<String, Object> api;
        try {
            boolean foundData = hasData(check.call());
            api = new LinkedHashMap<>();
            api.put("status", foundData ? "UP" : "DOWN");
            api.put("foundData", foundData);
        } catch (Exception e) {
            LOG.warn("Critical API check failed: {}", name, e);
            api = down(e.getClass().getSimpleName());
        }
        api.put("durationMs", System.currentTimeMillis() - start);
        return api;
    }

    private Map<String, Object> result(String name, Future<Map<String, Object>> future) {
        if (future.isCancelled()) {
            // cancel() does not unblock a JDBC call: set a query timeout on the database side too
            LOG.warn("Critical API check timed out: {} (> {} ms)", name, timeoutMs);
            return down("no response within " + timeoutMs + " ms");
        }
        try {
            return future.get(); // already finished: does not wait
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return down("interrupted");
        } catch (ExecutionException e) {
            return down(e.getCause().getClass().getSimpleName());
        }
    }

    private static Map<String, Object> down(String error) {
        Map<String, Object> api = new LinkedHashMap<>();
        api.put("status", "DOWN");
        api.put("foundData", false);
        api.put("error", error); // exception class only: no technical detail in the JSON
        return api;
    }

    private static boolean hasData(Object data) {
        if (data == null) {
            return false;
        }
        if (data instanceof Collection) {
            return !((Collection<?>) data).isEmpty();
        }
        if (data instanceof Map) {
            return !((Map<?, ?>) data).isEmpty();
        }
        if (data instanceof Number) {
            return ((Number) data).longValue() > 0;
        }
        if (data instanceof Boolean) {
            return (Boolean) data;
        }
        if (data instanceof Optional) {
            return ((Optional<?>) data).isPresent();
        }
        return true;
    }

    @PreDestroy
    public void stop() {
        executor.shutdownNow();
    }
}
```

`application.properties`:

```properties
# Entry "critical" in /health (removed if false)
management.health.critical.enabled=true
# Total time for all checks
management.health.critical.timeout-ms=3000
# Checks to run, empty = all
management.health.critical.apis=commandes,factures
# /health result cached 30 s: the checks run at most twice a minute
endpoints.health.time-to-live=30000
```

Response of `GET /health` (Spring Boot 1.5 format, details at the same level as `status`):

```json
{
  "status": "DOWN",
  "critical": {
    "status": "DOWN",
    "commandes": { "status": "UP", "foundData": true, "durationMs": 14 },
    "factures": { "status": "DOWN", "foundData": false, "error": "no response within 3000 ms" }
  },
  "diskSpace": { "status": "UP", "total": 63251804160, "free": 31316164608, "threshold": 10485760 },
  "db": { "status": "UP", "database": "PostgreSQL", "hello": 1 }
}
```

Morning check (Spring Boot 1.5 has no `/health/critical` path: read the `critical` entry):

```bash
curl -s http://127.0.0.1:8081/health | jq '.critical'
```

**Expected result:**

All critical APIs OK:

```
$ curl -s -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8081/health
200
$ curl -s http://127.0.0.1:8081/health | jq '.critical'
{
  "status": "UP",
  "commandes": { "status": "UP", "foundData": true, "durationMs": 14 },
  "factures": { "status": "UP", "foundData": true, "durationMs": 22 }
}
```

One critical API DOWN: HTTP `503`, the JSON shown above, and a WARN line in the application log:

```
WARN [] 2817 --- [critical-health] c.e.support.CriticalHealthIndicator : Critical API check failed: commandes
org.springframework.transaction.CannotCreateTransactionException: Could not open JPA EntityManager for transaction; ...
WARN [] 2817 --- [nio-8081-exec-2] c.e.support.CriticalHealthIndicator : Critical API check timed out: factures (> 3000 ms)
```

With `management.health.critical.apis=commandes`, only `commandes` appears. With `management.health.critical.enabled=false`, the `critical` entry is gone.

Note: `/health` returns 503 as soon as one critical API is DOWN. Do not use `/health` to restart the application or remove it from a load balancer.

## Step 6 – Baseline per route, then SLOs

Kibana Discover, ES|QL, after 14 days of logs (test the GROK pattern on a few lines first). The figures come from the HTTP lines of step 3, so they cover every API and every status code:

```
FROM logs-*
| WHERE service.name == "app-commandes" AND @timestamp > NOW() - 14 days
| GROK message "HTTP %{WORD:method} %{NOTSPACE:route} criticality=%{WORD:criticality} status=%{INT:status:int} durationMs=%{INT:duration_ms:int}"
| WHERE status IS NOT NULL
| STATS calls = COUNT(*),
        errors_5xx = COUNT(status >= 500 OR NULL),
        p95_ms = PERCENTILE(duration_ms, 95)
  BY criticality, method, route
| EVAL availability_pct = ROUND(100.0 * (calls - errors_5xx) / calls, 2),
       calls_per_day = calls / 14
| SORT criticality, calls DESC
```

`service.name` is the field set by the Filebeat configuration of the application. If the log centralisation epic already extracts these fields at ingest time, use them and remove the GROK line.

**Expected result** (illustrative figures): one row per route. `calls_per_day` fills the inventory sheet; `p95_ms` and `availability_pct` are used to set the SLO table.

| criticality | method | route | calls | errors_5xx | p95_ms | availability_pct | calls_per_day |
|---|---|---|---|---|---|---|---|
| critical | GET | /api/commandes/{id} | 84210 | 42 | 640 | 99.95 | 6015 |
| critical | GET | /api/factures/{id} | 12530 | 3 | 720 | 99.98 | 895 |
| standard | GET | /api/referentiels/pays | 50112 | 0 | 35 | 100.0 | 3579 |

SLO table (*example values only*, replace with values derived from the baseline):

| Class | Availability | p95 latency | 5xx error rate |
|---|---|---|---|
| Critical | 99.5 % | < 800 ms | < 0.5 % |
| Standard | 99 % | < 2,000 ms | < 2 % |

## Step 7 – Alerts

a) Critical APIs, every minute (Heartbeat, on the monitoring server). Port 8081 must be reachable from the monitoring server: set `management.address` to the internal network interface and open port 8081 to the monitoring server only (firewall), since the details are not protected.

```yaml
- type: http
  id: app-commandes-health-critical
  name: "app-commandes - critical APIs"
  schedule: '@every 1m'
  timeout: 10s
  urls: ["http://<host>:8081/health"]
  check.response.status: [200]
```

Kibana rule: *Synthetics monitor status*, monitor down 2 checks in a row.

b) Error rate and latency of critical APIs: Kibana rule *Elasticsearch query*, ES|QL, every minute, time window 5 min. The rule uses `criticality`, so a new critical API is covered without changing the rule:

```
FROM logs-*
| WHERE service.name == "app-commandes"
| GROK message "HTTP %{WORD:method} %{NOTSPACE:route} criticality=%{WORD:criticality} status=%{INT:status:int} durationMs=%{INT:duration_ms:int}"
| WHERE criticality == "critical"
| STATS calls = COUNT(*),
        errors_5xx = COUNT(status >= 500 OR NULL),
        p95_ms = PERCENTILE(duration_ms, 95)
  BY route
| EVAL error_rate_pct = 100.0 * errors_5xx / calls
| WHERE error_rate_pct > 0.5 OR p95_ms > 800
```

Thresholds come from the SLO table. Create the same rule with `criticality == "standard"` and the standard thresholds.

c) Application silent: rule *Elasticsearch query*, KQL `service.name : "app-commandes"`, fires when the count is below 1 over 15 min.

Note: with the Basic licence, Kibana cannot send emails or Teams messages (Gold licence or ElastAlert2 needed).

**Expected result:**

- a) Heartbeat documents for the monitor `app-commandes - critical APIs`: `monitor.status: "up"` and `http.response.status_code: 200` when everything is OK. When one critical API is DOWN: `monitor.status: "down"` and `http.response.status_code: 503`, and after 2 checks the rule is *Active*.
- b) The ES|QL rule returns no row when the SLOs are met. When a threshold is exceeded, it returns one row per route in trouble, which becomes the alert context:

| route | calls | errors_5xx | p95_ms | error_rate_pct |
|---|---|---|---|---|
| /api/factures/{id} | 120 | 9 | 3010 | 7.5 |

- c) The silent application rule becomes *Active* about 15 min after the application stops writing logs (for example when it is stopped).
- In every case, the alert appears as *Active* in Kibana (*Stack Management > Rules*) and the configured action is executed.

## Step 8 – Validation (test environment)

| Scenario | How | Expected |
|---|---|---|
| Database stopped | `sudo systemctl stop postgresql` | `/health` 503, `critical.<api>` DOWN with the exception class; a call to the API gives an ERR line and an HTTP line `status=500`; alert within about 2 min |
| Database hangs | `sudo iptables -A OUTPUT -p tcp --dport 5432 -j DROP` (remove with `-D`) | DOWN "no response within 3000 ms" |
| Empty response | Remove the reference data in the test database | DOWN, `"foundData": false`, `size=0` in the OUT log line |

Also check that a call to a route whose method has `@LogInOut(critical = true)` gives `criticality=critical` in the IN/OUT and HTTP lines, and a call to another route `criticality=standard`.

For each scenario, take the `X-Request-Id` header of the response (or the `requestId` of a log line) and search it in Discover: all the log lines of the request must come back.

**Expected result** (the exception class depends on the data access layer):

Database stopped:

```
$ curl -s http://127.0.0.1:8081/health | jq '.critical.commandes'
{ "status": "DOWN", "foundData": false, "error": "CannotCreateTransactionException", "durationMs": 31 }
```

Database hangs:

```
$ curl -s http://127.0.0.1:8081/health | jq '.critical.factures'
{ "status": "DOWN", "foundData": false, "error": "no response within 3000 ms" }
```

Empty response:

```
$ curl -s http://127.0.0.1:8081/health | jq '.critical.commandes'
{ "status": "DOWN", "foundData": false, "durationMs": 9 }
```

Search by requestId in Discover (KQL `message : "a3f91d27-5c0e-4e8b-9f61-2d7b3c8e4a10"`): the lines of the request, in order:

```
INFO  support.inout : IN  CommandeService.parStatut criticality=critical args=[ACTIVE]
INFO  c.e.commandes.CommandeService : recherche des commandes ACTIVE
WARN  support.inout : ERR CommandeService.parStatut criticality=critical durationMs=31 error=...
INFO  support.http  : HTTP GET /api/commandes criticality=critical status=500 durationMs=35
```

## Step 9 – Runbook template

```markdown
# Runbook – app-commandes
## Useful links
- Critical APIs: curl -s http://127.0.0.1:8081/health | jq '.critical'
- Logs: Kibana Discover, service.name : "app-commandes" (critical APIs: add and message : "criticality=critical")
## Critical APIs and SLOs
| Route | Annotated method | Name in /health critical | Availability | p95 | 5xx error rate |
## Known incidents
### API DOWN "no response within 3000 ms"
1. Thread dump: jstack <pid> > dump.txt (or curl -s http://127.0.0.1:8081/dump > dump.json)
2. Detailed logs for 10 min: POST {"configuredLevel":"DEBUG"} to http://127.0.0.1:8081/loggers/<package>
3. ...
## Contacts and escalation
```

**Expected result:** one runbook per application, stored in the team wiki and linked in the ticket, with the critical API table filled, for example:

| Route | Annotated method | Name in /health critical | Availability | p95 | 5xx error rate |
|---|---|---|---|---|---|
| GET /api/commandes/{id} | CommandeService.parId | commandes | 99.5 % | < 800 ms | < 0.5 % |
| GET /api/factures/{id} | FactureService.parId | factures | 99.5 % | < 800 ms | < 0.5 % |