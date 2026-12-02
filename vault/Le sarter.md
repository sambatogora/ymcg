**Type :** Story
**Titre :** [VAULT] Créer le starter Spring Boot interne pour l'intégration Vault

## Contexte
Plusieurs projets backend doivent lire leurs secrets dans Vault. Un starter commun évite que chaque équipe réécrive la même configuration et garantit les mêmes conventions partout.

## À réaliser
- Module Maven `[groupId]:[nom]-vault-spring-boot-starter`, publié sur [Nexus / Artifactory]
- Basé sur `spring-cloud-starter-vault-config`, versions gérées par le BOM Spring Cloud
- Chargement des secrets via `spring.config.import=vault://`
- Authentification AppRole : role-id en propriété, secret-id fourni par variable d'environnement ou fichier
- Backend KV v2, convention de chemins : `secret/<application>/<profil>` [à valider avec les Ops]
- Fail-fast + retry au démarrage si Vault est indisponible
- Truststore TLS configurable
- Profil `local` : Vault désactivé ou Vault en mode dev via docker-compose
- Tests d'intégration avec Testcontainers (module Vault)
- README : ajout du starter, nommage des clés, ajout d'un secret, dev local

## Points d'attention
- Version cible : Spring Boot [à compléter]. Les projets sur une version antérieure devront d'abord monter de version ou disposer d'une variante du starter.
- Les clés dans Vault doivent porter le nom des propriétés Spring (ex. `spring.datasource.password`) : aucun changement de code dans les projets.

## Critères d'acceptation
- [ ] Starter publié et versionné
- [ ] Une application de démo démarre et lit ses secrets depuis Vault
- [ ] Démarrage en échec explicite si Vault est injoignable ou si l'auth échoue
- [ ] Tests d'intégration verts en CI
- [ ] README relu par un autre dev

**Dépend de :** [OPS] Provisionnement Vault (pour les tests sur un vrai environnement)




Bonjour, je reviens vers toi sur le projet common pour Vault.

Comme plusieurs applications différentes vont l'utiliser, je propose d'en faire un starter Spring Boot dédié plutôt qu'une lib common générique :

• Chaque application ajoute une seule dépendance et Vault est configuré automatiquement, sans @Import ni copie de config. C'est la convention officielle Spring Boot pour les librairies partagées.
• Une application qui n'est pas encore migrée n'embarque pas Vault : chaque projet migre à son rythme, sans risque pour les autres.
• Le starter a son propre versioning : une évolution liée à Vault n'oblige pas toutes les applications à monter de version du common.
• Si les applications n'ont pas toutes la même version de Spring Boot, on gère la compatibilité dans un seul module ciblé.

Nom proposé : xxx-vault-spring-boot-starter.

Si tu veux, on peut en parler 10 minutes.