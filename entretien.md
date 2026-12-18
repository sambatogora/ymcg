# Guide d'entretien – Sandeepkumar Yadav (développeur Java)

18/12/2026

## Synthèse du profil

Le CV ne montre aucune expérience Java ni Spring Boot : c'est un profil progiciel bancaire (Triple'A Plus), reporting et support de production, pas un profil de développeur Java.

| Période | Entreprise | Poste | Activité principale |
| --- | --- | --- | --- |
| 06/2024 – aujourd'hui | Cognizant | Manager – Projects | Rapports Actuate, écrans et formats TAP, scripts shell |
| 10/2022 – 05/2024 | BA Continuum (Bank of America) | Software Engineer II | Rapports Actuate et MicroStrategy |
| 11/2018 – 09/2022 | Cognizant | Senior Project Associate | TAP, support de production, batchs mainframe (client à Amsterdam) |
| 08/2014 – 11/2018 | Infrosofttech (Kiya.ai) | Associate Consultant | TAP et Actuate en maintenance (client à Jersey) |

**Ce que le CV montre**

- 12 ans dans la gestion de fortune, dont plus de 10 ans sur Triple'A Plus (TAP), un progiciel de gestion de portefeuilles.
- Reporting avec Actuate eRD Pro et MicroStrategy.
- Scripts shell Unix pour extraire et comparer des données.
- SQL sur Sybase et SQL Server, sans aucun détail.
- Intégration : mappings WTX, couche de services OData, interfaçage de TAP, migrations de données.
- Production : incidents, gestion des changements, suivi des batchs mainframe (OPC).
- Métier : front et back office, valorisation, performance ; mentions de T24 et CA-Titres.

**Ce qui manque pour le poste**

- Java, Spring Boot, conception d'API REST, JPA/Hibernate.
- Tests automatisés (JUnit), Maven ou Gradle, CI/CD.
- Messaging (Kafka, MQ) et architecture microservices.

**Points à clarifier**

- Le PG-DAC (diplôme C-DAC) couvre en général Java : quand l'a-t-il obtenu, et a-t-il codé en Java depuis ?
- Son titre actuel est « Manager – Projects », mais les tâches décrites sont du développement : quelle part de code, encadre-t-il une équipe ?
- « Design, implement and maintain UNIX environments » est une affirmation forte pour un profil reporting : à tester.
- « Service layer web API (OData) » : l'a-t-il consommée ou développée ?

**Conséquence pour l'entretien** : poser le filtre Java tôt. S'il échoue sur les bases, réduire la partie Java et évaluer ses vrais points forts (SQL, données, intégration).

## Déroulé proposé (1 h)

L'entretien se fait en anglais, comme le CV : les questions sont écrites en anglais, les notes en français.

1. Accueil et présentation du poste (5 min).
2. Parcours et vérification du CV (10 min), en posant tout de suite la question sur son expérience Java.
3. Filtre Java et Spring Boot (15 min) : commencer au niveau 1 et s'arrêter dès qu'il échoue à 2 questions sur 4.
4. SQL et base de données (15 min).
5. Intégration, batch et production (10 min). Si le filtre Java est réussi, remplacer cette étape par le mini cas pratique.
6. Ses questions (5 min).

## Questions de vérification du CV

Ces questions servent à savoir ce qu'il a vraiment fait lui-même : demander à chaque fois un exemple précis, avec des chiffres.

1. *Have you written Java code in a professional project? When was the last time, and what did you build?*
   - Attendu : un projet, une date, ce qu'il a codé lui-même. « During my PG-DAC » veut dire qu'il n'en a pas fait depuis.
2. *Your title is Manager – Projects. How much of your week is hands-on development? Do you manage people?*
   - Attendu : une part de code réaliste et la taille de l'équipe s'il en encadre une.
3. *Walk me through one integration between TAP and another system that you built: source, format, transport, error handling.*
   - Attendu : un flux concret (fichier, XML, MQ), qui envoie quoi, la gestion des rejets et des reprises.
4. *What is WTX used for in your project? Describe one map you wrote.*
   - Attendu : arbres de types (type trees), cartes d'entrée et de sortie (cards), règles de transformation.
5. *You mention the OData service layer. Did you consume it or build it? With which language?*
   - Attendu : il distingue clairement consommer une API et en développer une.
6. *Describe a data migration to or from TAP: volume, steps, and how you proved the data was correct.*
   - Attendu : des volumes chiffrés, des comptages et rapprochements source/cible, un plan de retour arrière.
7. *Tell me about a production incident you solved, a data or performance issue. How did you find the root cause?*
   - Attendu : une démarche (logs, requêtes SQL, plan d'exécution), le correctif, et ce qui empêche le problème de revenir.
8. *What does one of your shell scripts do? How do you handle errors and logs in it?*
   - Attendu : codes retour (`$?`, `set -e`), redirection des logs, commandes courantes (grep, awk, sed, cron).

## Java et Spring Boot (filtre)

Passer au niveau suivant seulement s'il répond correctement à au moins 3 questions sur 4.

**Niveau 1 – bases Java**

1. *What is the difference between an interface and an abstract class?*
   - Attendu : on peut implémenter plusieurs interfaces mais hériter d'une seule classe ; une classe abstraite a des champs et des constructeurs ; méthodes `default` dans les interfaces depuis Java 8.
2. *When would you use a List, a Set or a Map? Give a real example.*
   - Attendu : List pour l'ordre et les doublons, Set pour l'unicité, Map pour l'accès par clé.
3. *Why must equals() and hashCode() be consistent?*
   - Attendu : deux objets égaux doivent avoir le même hashCode, sinon HashMap et HashSet ne les retrouvent pas.
4. *What is the difference between checked and unchecked exceptions?*
   - Attendu : une checked (IOException) doit être déclarée ou capturée ; une unchecked hérite de RuntimeException (NullPointerException).

**Niveau 2 – Java moderne et Spring Boot**

1. *Using streams, keep the trades above 10,000 and group them by currency.*
   - Attendu : `trades.stream().filter(t -> t.getAmount() > 10_000).collect(Collectors.groupingBy(Trade::getCurrency))`. Bonus s'il propose `BigDecimal` pour les montants.
2. *What is dependency injection, and how does Spring do it?*
   - Attendu : le conteneur Spring crée les beans et les fournit aux classes qui en dépendent ; injection par constructeur recommandée.
3. *How do you expose a REST endpoint that returns a portfolio by its id?*
   - Attendu : `@RestController`, `@GetMapping("/portfolios/{id}")`, `@PathVariable`, un DTO ou un `ResponseEntity`, une 404 si le portefeuille n'existe pas.
4. *How do you read data from a database in Spring Boot?*
   - Attendu : Spring Data JPA (`JpaRepository`) ou `JdbcTemplate`, datasource configurée dans `application.yml`.

**Niveau 3 – si les niveaux 1 et 2 sont réussis**

1. *Why does a @Transactional method called from the same class not start a transaction?*
   - Attendu : Spring passe par un proxy, et un appel interne à la classe ne passe pas par ce proxy.
2. *What is the N+1 problem with JPA, and how do you fix it?*
   - Attendu : une requête en plus par entité liée ; correction avec `JOIN FETCH`, `@EntityGraph` ou un batch size.
3. *How do you test a Spring Boot service?*
   - Attendu : JUnit 5 et Mockito pour les tests unitaires, `@SpringBootTest` ou `@WebMvcTest` pour les tests d'intégration.

## SQL et base de données

C'est son point fort supposé : le faire écrire dans un éditeur partagé, pas seulement en parler. Lui donner ce schéma :

```
portfolio(id, client_name, currency)
instrument(id, isin, name, currency)
position(portfolio_id, instrument_id, quantity, market_value, valuation_date)
```

**Exercices écrits**

1. *Give the total market value per portfolio on 2026-12-17, only for portfolios above 1,000,000.*
   - Attendu : `SUM(market_value)`, la date dans le `WHERE`, `GROUP BY portfolio_id`, `HAVING SUM(market_value) > 1000000`. Piège : le filtre sur la somme va dans le `HAVING`, pas dans le `WHERE`.
2. *List the instruments that are not held in any portfolio.*
   - Attendu : `LEFT JOIN` avec `WHERE p.instrument_id IS NULL`, ou `NOT EXISTS`. Bonus s'il sait pourquoi `NOT IN` est risqué avec des NULL.
3. *For each portfolio, return the latest valuation date.*
   - Attendu : `MAX(valuation_date)` avec `GROUP BY`. Bonus : `ROW_NUMBER() OVER (PARTITION BY portfolio_id ORDER BY valuation_date DESC)` pour récupérer toute la ligne.
4. *Find duplicate positions: same portfolio, instrument and date.*
   - Attendu : `GROUP BY` sur les trois colonnes avec `HAVING COUNT(*) > 1`.

**Questions orales**

1. *A query that took 2 seconds now takes 2 minutes in production. What do you check?*
   - Attendu : le plan d'exécution, un index manquant ou non utilisé, des statistiques à jour, l'évolution des volumes, les verrous.
2. *What is an index, and when can it make things worse?*
   - Attendu : il accélère les lectures mais ralentit les insertions et les mises à jour ; peu utile sur une colonne peu sélective.
3. *What is a deadlock, and how do you reduce the risk?*
   - Attendu : deux transactions qui s'attendent mutuellement ; des transactions courtes, toujours le même ordre d'accès aux tables.
4. *What does a transaction guarantee? Explain ACID in your own words.*
   - Attendu : atomicité, cohérence, isolation, durabilité, expliquées avec un exemple concret comme un virement.

## Intégration, batch et production

Ces questions s'appuient sur son expérience réelle (flux TAP, batchs mainframe, changements en production) : il doit pouvoir y répondre avec des cas vécus.

1. *To exchange data between two systems, when do you choose a file, a REST API or a message queue?*
   - Attendu : un fichier pour les gros volumes en différé, une API pour l'unitaire et le synchrone, une file de messages pour découpler les systèmes et absorber les pics.
2. *A nightly batch fails after processing half of a 2-million-line file. How do you restart it safely?*
   - Attendu : des points de reprise, un traitement par lots, des opérations idempotentes, aucun double chargement.
3. *How do you make sure the same file is never loaded twice?*
   - Attendu : un identifiant ou une empreinte du fichier enregistrés, l'archivage après traitement, un contrôle avant chargement.
4. *Have you used a message broker (IBM MQ, Kafka, RabbitMQ)? What happens if the consumer crashes?*
   - Attendu : les messages non acquittés sont relivrés, donc le traitement doit être idempotent.
5. *How do you prepare a production deployment and its rollback?*
   - Attendu : la demande de changement (CRQ), un plan de déploiement, des tests de non-régression, un plan de retour arrière, des vérifications après la mise en production.

## Mini cas pratique (15 min)

Ce cas ne se fait que si le filtre Java est réussi. Énoncé à lire au candidat :

> Every night, a custodian sends a CSV file of positions (portfolio, ISIN, quantity, price, date). Load it into a database, reject invalid lines, and expose GET /portfolios/{id}/valuation, which returns the total value. Describe your design, then write the main Java classes.

**Ce qu'on observe**

- Un découpage en couches : contrôleur, service, repository.
- La validation des lignes, avec un fichier ou une table de rejets qui donne la raison de chaque rejet.
- Une lecture en flux ou par lots, sans charger tout le fichier en mémoire.
- L'idempotence : relancer le même fichier ne crée pas de doublons.
- `BigDecimal` pour les prix et les montants.
- Au moins un test unitaire du calcul de valorisation.

Si le filtre Java a échoué, demander le même cas en SQL et en description de flux, pour juger sa logique sur les données.

## Signaux d'alerte et signaux positifs

**Signaux d'alerte**

- Il ne peut écrire aucune ligne de Java, même simple.
- Il décrit les outils (écrans TAP, Actuate) sans expliquer la logique des données derrière.
- Il ne sait pas dire s'il a consommé ou développé l'API OData.
- Ses incidents restent vagues : ni cause identifiée, ni correctif précis.
- Il ignore les commandes Unix de base alors que le CV parle d'administrer des environnements Unix.

**Signaux positifs**

- Un SQL juste et rapide, `HAVING` et jointures externes compris.
- Des exemples chiffrés : volumes, temps de traitement, nombre d'incidents.
- Une bonne compréhension métier : valorisation, performance, flux entre front et back office.
- Une démarche rigoureuse en production : analyse de cause, plan de retour arrière.
- Il reconnaît ses lacunes en Java et montre ce qu'il a fait pour progresser.

## Grille de notation

Noter chaque critère de 1 à 4, puis multiplier par son poids : le total maximum est de 52 points.

| Critère | Poids | 1 – insuffisant | 2 – à renforcer | 3 – conforme | 4 – solide | Note (1–4) |
| --- | --- | --- | --- | --- | --- | --- |
| Java | 3 | N'écrit aucun code | Bases scolaires | Niveaux 1 et 2 réussis | Niveau 3 réussi |  |
| Spring Boot | 3 | Inconnu | Notions théoriques | Sait créer une API et lire une base | Maîtrise transactions, JPA et tests |  |
| SQL et base de données | 2 | Erreurs sur GROUP BY et jointures | Requêtes simples justes | 4 exercices réussis | Maîtrise optimisation et verrous |  |
| Intégration et batch | 2 | Aucun exemple concret | Exemples vagues | Flux expliqué de bout en bout | Reprise et idempotence maîtrisées |  |
| Production et qualité | 1 | Pas de démarche | Démarche partielle | Analyse de cause claire | Prévention et retour arrière maîtrisés |  |
| Communication en anglais | 1 | Difficile à suivre | Compréhensible avec effort | Claire | Claire et structurée |  |
| Connaissance métier | 1 | Aucune | Notions | Bonne | Experte |  |

Seuils proposés : 39 points ou plus, favorable ; de 30 à 38, à discuter ; moins de 30, défavorable. Une note de 1 en Java ou en Spring Boot rend l'avis défavorable pour ce poste, quel que soit le total.