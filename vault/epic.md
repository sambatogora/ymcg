**Titre :** Gestion centralisée des secrets avec HashiCorp Vault

## Contexte
Les secrets applicatifs (credentials BDD, brokers, clés API…) sont stockés dans un dépôt Git. Conséquences :
- Les secrets sont lisibles par toute personne qui a accès au dépôt, historique compris
- Aucun audit de qui accède à quel secret
- Aucune rotation, et toute rotation manuelle est risquée
- Aucun cloisonnement par application

## Objectif
Sortir tous les secrets du dépôt Git et les centraliser dans HashiCorp Vault. Chaque application (microservices et monolithes Spring Boot) récupère ses secrets au démarrage avec des droits limités à son propre périmètre.

## Valeur attendue
- Réduction du risque de fuite de secrets
- Traçabilité complète des accès (audit)
- Rotation des secrets possible sans redéploiement manuel complexe
- Intégration standardisée et identique pour toutes les applications

## Découpage
1. [OPS] Provisionnement du cluster Vault HA sur tous les environnements
2. [DEV] Starter Spring Boot interne pour l'intégration Vault (Spring Cloud Vault, AppRole, conventions de chemins)
3. [DEV] Intégration pilote sur une application : [à choisir]
4. Inventaire des secrets du dépôt Git et migration vers Vault
5. Généralisation à toutes les applications (microservices + monolithes)
6. Rotation de tous les secrets exposés dans Git, puis archivage du dépôt et retrait des accès
7. Documentation et onboarding des équipes (comment ajouter ou lire un secret)

## Critères de succès
- [ ] Aucune application ne lit plus ses secrets depuis Git ou depuis un fichier de configuration
- [ ] 100 % des secrets inventoriés sont migrés dans Vault
- [ ] Tous les secrets qui ont été exposés dans Git ont été changés
- [ ] Dépôt Git des secrets archivé, accès retirés
- [ ] Audit Vault actif et consultable

## Hors périmètre (phase 2)
- Secrets dynamiques (ex. credentials BDD générés à la volée)
- Utilisation de Vault comme PKI pour les certificats

## Risques et dépendances
- Vault devient critique : s'il est indisponible, les applications ne peuvent plus démarrer. La HA et la supervision sont des prérequis.
- Livraison sécurisée du secret_id AppRole aux applications, à définir avec les Ops
- Secrets oubliés pendant l'inventaire
- La rotation de certains secrets nécessite une coordination avec des tiers (partenaires, fournisseurs d'API)

## Jalons
[à compléter : date pilote, date généralisation, date archivage du dépôt Git]