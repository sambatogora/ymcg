**Titre :** Centraliser les secrets des applications dans HashiCorp Vault

## User story
**En tant qu'** équipe de développement,
**je veux** que nos applications Spring Boot récupèrent leurs secrets depuis HashiCorp Vault plutôt que depuis le dépôt Git,
**afin de** supprimer les secrets en clair, de contrôler et tracer qui y accède, et de pouvoir les renouveler sans modifier le code.

## Contexte
Les secrets (mots de passe BDD, credentials des services, clés API) sont aujourd'hui stockés en clair dans le dépôt Git [nom du dépôt]. Toute personne ayant accès au dépôt, ou à son historique, peut les lire. Ils ne sont jamais renouvelés et leurs accès ne sont pas tracés.
HashiCorp Vault a été retenu comme solution de gestion des secrets.

## Objectifs
- Plus aucun secret en clair dans le code ni dans les dépôts Git
- Accès limité au strict nécessaire : chaque application ne lit que ses propres secrets
- Traçabilité : chaque accès à un secret est journalisé
- Rotation des secrets possible sans livraison de code
- Une intégration identique pour toutes les applications Spring (microservices et monolithes)

## Critères d'acceptation
- [ ] Les secrets du dépôt Git [nom] sont migrés dans Vault et régénérés (anciennes valeurs révoquées)
- [ ] Les applications [périmètre à préciser] démarrent sans aucun secret dans leur configuration ni dans un dépôt Git
- [ ] Chaque application s'authentifie auprès de Vault avec sa propre identité et n'accède qu'à ses propres secrets
- [ ] Les accès aux secrets sont visibles dans l'audit log de Vault
- [ ] Un secret modifié dans Vault est pris en compte sans modification de code
- [ ] Un scan de secrets en CI bloque toute réintroduction de secret dans les dépôts

## Hors périmètre
Les choix techniques détaillés (pattern d'intégration, authentification, déploiement de Vault) sont traités dans le Spike [clé Jira].
