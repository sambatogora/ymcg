# 🟣 ÉPIQUE

## Titre
Centralisation des logs applicatifs dans Kibana (Filebeat → Elasticsearch)

## Contexte
Aujourd'hui, pour lire les logs des applis Spring Boot, il faut se connecter en SSH sur chaque serveur et utiliser `cat`/`tail`. C'est lent et ça demande un accès serveur. On ne peut pas non plus chercher dans plusieurs applis à la fois.

## Objectif
Chaque appli backend contient sa config Filebeat dans `src/main/resources/filebeat/filebeat.yml`, déployée en même temps qu'elle. Filebeat envoie les logs vers Elasticsearch, et on les consulte dans Kibana.

## Convention commune (à respecter dans toutes les US)
- Emplacement : `src/main/resources/filebeat/filebeat.yml`
- Input `filestream` pointant sur le fichier de log de l'appli
- Champs ajoutés : `service.name` = nom de l'appli, `environment` = dev / recette / prod
- Multiline : une stack trace Java = un seul événement
- Aucun mot de passe ni clé API en clair (variables d'environnement ou keystore Filebeat)
- Au déploiement, `filebeat.yml` est copié sur le serveur, **hors du JAR**, à l'endroit où Filebeat le lit

## Prérequis (infra/ops)
- Elasticsearch et Kibana accessibles depuis les serveurs des applis
- Un compte ou une clé API Filebeat avec les droits d'écriture
- Filebeat installé sur les serveurs
- Une data view Kibana créée (ex. `logs-*`)

## Applis concernées (1 US par appli)
| Appli | Ticket |
|---|---|
|  |  |
|  |  |
|  |  |

## Hors périmètre
Monitoring des endpoints et alerting (épique dédiée)

## Definition of Done
Les logs de toutes les applis listées sont consultables dans Kibana, et il n'est plus nécessaire de passer par SSH pour les lire.

---

# 🟢 USER STORY (modèle identique pour chaque appli)

## Titre
[Logs Kibana] `<NOM_APPLI>` – Configurer Filebeat pour envoyer les logs vers Kibana

## User story
**En tant que** développeur ou membre du support,
**je veux** consulter les logs de `<NOM_APPLI>` dans Kibana,
**afin de** ne plus avoir à me connecter en SSH sur le serveur.

## Tâches
- [ ] Créer `src/main/resources/filebeat/filebeat.yml` en suivant la convention de l'épique
- [ ] Indiquer le chemin du fichier de log de l'appli (cohérent avec `logging.file.name` / `logging.file.path`)
- [ ] Ajouter les champs `service.name` et `environment`
- [ ] Configurer le multiline pour les stack traces
- [ ] Vérifier que le filtrage Maven ne remplace pas les variables `${...}` de Filebeat
- [ ] Mettre à jour le script ou pipeline de déploiement pour qu'il copie `filebeat.yml` sur le serveur, hors du JAR
- [ ] Vérifier dans Kibana sur l'environnement de recette

## Critères d'acceptation
- [ ] Le repo contient `src/main/resources/filebeat/filebeat.yml` conforme à la convention
- [ ] Après déploiement, `filebeat.yml` est présent sur le serveur en dehors du JAR, et Filebeat l'utilise
- [ ] Les logs de `<NOM_APPLI>` sont visibles dans Kibana en recette
- [ ] On peut filtrer par `service.name` et `environment`
- [ ] Une stack trace apparaît en un seul événement
- [ ] Aucun secret en clair dans le fichier
- [ ] Après rotation des logs, il n'y a ni doublon ni perte

**Lien :** Épique « Centralisation des logs applicatifs dans Kibana »
**Label :** `logs-kibana`