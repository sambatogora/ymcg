**Type :** Story
**Titre :** [VAULT] Migrer les secrets de [Projet X] vers Vault

## Contexte
Dans le cadre de l'epic Vault, [Projet X] doit lire ses secrets depuis Vault au lieu du dépôt Git.

## À réaliser
1. Inventaire des secrets du projet : fichiers `application*.yml/properties`, dépôt Git de secrets, variables CI/CD. Livrable : tableau clé / environnement / chemin Vault.
2. Demande de création de l'AppRole et de la policy en lecture seule sur `secret/[projet-x]/*` [Ops ou self-service — à définir]
3. Saisie des secrets dans Vault, pour chaque environnement
4. Ajout du starter dans le `pom.xml`
5. Suppression des valeurs sensibles des fichiers de config du projet
6. Configuration du pipeline de déploiement pour fournir role-id et secret-id
7. Déploiement et validation dans l'ordre : dev → recette → préprod → prod

## Critères d'acceptation
- [ ] L'application démarre sur tous les environnements avec ses secrets lus dans Vault
- [ ] Plus aucun secret en clair dans le repo (scan avec gitleaks ou équivalent)
- [ ] L'AppRole du projet ne peut pas lire les secrets d'un autre projet (testé)
- [ ] Inventaire ajouté à la liste consolidée de l'epic
- [ ] Procédure de rollback documentée

**Dépend de :** Starter Vault, [OPS] Provisionnement Vault
