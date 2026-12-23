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