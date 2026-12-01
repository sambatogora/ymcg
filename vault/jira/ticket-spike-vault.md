# [SPIKE] Intégration HashiCorp Vault et migration des secrets du dépôt Git : ADR et PoC

**Type :** Spike
**Timebox :** 3 jours [à ajuster]
**Labels :** security, secrets-management, architecture, spike

## Contexte

Les secrets des applications Spring Boot (mots de passe BDD, credentials PostgreSQL / Kafka / Elasticsearch / MinIO, clés API externes [à confirmer]) sont aujourd'hui stockés en clair dans le dépôt Git [nom du dépôt à compléter].

Risques actuels :

- Fuite de secrets via Git (historique compris)
- Aucune rotation des secrets
- Aucun audit des accès
- Aucun contrôle d'accès fin par microservice

La solution retenue est HashiCorp Vault, et ces secrets doivent y être migrés.

## Objectif

Définir l'intégration de HashiCorp Vault dans la nouvelle architecture (RKE2), documenter les choix dans un ADR et prouver la faisabilité sur un microservice, de la migration de ses secrets depuis le dépôt Git jusqu'à leur consommation par l'application.

## Questions à trancher

1. **Pattern d'intégration :**
   - Vault Secrets Operator (synchronisation vers des Secrets K8s natifs, aucun changement de code)
   - Starter Spring Cloud Vault partagé (dépendance Maven commune, couvre tout le parc Spring, y compris hors cluster)
   - Vault Agent Injector (sidecar qui écrit les secrets dans des fichiers)
   - Si le dépôt Git est le backend d'un Spring Cloud Config Server : backend composite Git + Vault (seul le Config Server parle à Vault ; contrepartie : il a accès à tous les secrets)
2. **Authentification :** auth method Kubernetes, avec un ServiceAccount dédié et une policy en moindre privilège par microservice.
3. **Secrets engines :** KV v2 en phase 1. Credentials PostgreSQL dynamiques en phase 2 (à évaluer).
4. **Exploitation :** déploiement Helm en HA (stockage Raft), stratégie d'unseal, sauvegarde/restauration (snapshots Raft), audit log, monitoring.
5. **Dev local et tests :** Vault en mode dev dans docker-compose, Testcontainers pour les tests d'intégration.
6. **Migration des secrets Git → Vault :**
   - Convention de chemins KV v2 (proposition : `secret/<application>`, `secret/<application>/<profil>`, `secret/mytower-shared`)
   - Méthode d'import : script rejouable qui lit le dépôt et écrit dans Vault, sans secret en argument de ligne de commande (historique shell) ni dans les logs CI
   - Rotation : toutes les valeurs présentes dans l'historique Git sont compromises ; elles sont régénérées pendant la migration, pas recopiées
   - Nettoyage : suppression des secrets du dépôt, puis purge de l'historique ou archivage du dépôt avec accès restreint
   - Prévention : scan de secrets en CI (ex. gitleaks) pour empêcher toute réintroduction

## Hors périmètre

- Migration des secrets des autres services (Epic suivante, une story par service)
- Mise en production

## Livrables

- ADR (pattern d'intégration, authentification, exploitation, migration)
- PoC sur le microservice [à choisir], déployé sur l'environnement [dev / recette]
- Inventaire des secrets du dépôt Git, par application et par environnement
- Script ou procédure d'import Git → Vault
- Plan de migration par service (ordre de bascule et rollback)
- Plan de rotation des secrets exposés
- Draft de runbook : unseal, backup/restore, rotation d'un secret
- Proposition de découpage de l'Epic de migration (une story par microservice + estimation)

## Critères d'acceptation

- [ ] L'ADR (pattern d'intégration, auth, exploitation, migration) est rédigé et validé par [à compléter]
- [ ] HashiCorp Vault est déployé via Helm sur l'environnement [dev]
- [ ] Inventaire complet des secrets du dépôt [nom], par application et par environnement
- [ ] Les secrets du microservice PoC sont dans Vault (KV v2), selon la convention de chemins validée
- [ ] Ces secrets ont été régénérés et les anciennes valeurs révoquées
- [ ] Le dépôt Git ne contient plus les secrets du microservice PoC
- [ ] Le microservice PoC démarre sans aucun secret en clair dans le dépôt ni dans application.yml
- [ ] Le microservice s'authentifie via Kubernetes auth (aucun token statique)
- [ ] Test négatif : le microservice ne peut pas lire un chemin de secret qui ne lui appartient pas
- [ ] La modification d'un secret dans Vault est prise en compte par l'application, avec le mécanisme et le délai documentés
- [ ] La restauration d'un snapshot est testée
- [ ] L'audit log est activé et un accès au secret y est tracé
- [ ] Les tests d'intégration tournent en local sans secret réel
- [ ] Le scan de secrets en CI ne remonte aucune alerte sur le microservice PoC
- [ ] Le script de migration est documenté et rejouable
- [ ] Le plan de rotation des secrets exposés est validé

## Prérequis / dépendances

- Accès au cluster RKE2 [env] avec les droits Helm et la création de namespace
- Accès au dépôt Git [nom]
- Responsable identifié pour chaque secret (personne habilitée à le régénérer)

## Risques identifiés

- Vault devient une dépendance critique au démarrage des pods (indisponibilité = pods qui ne démarrent pas)
- Avec VSO, les secrets sont stockés en Secrets K8s dans etcd : vérifier le chiffrement au repos et le RBAC
- Unseal : à définir selon l'hébergement (manuel avec Shamir, ou auto-unseal avec KMS/HSM)
