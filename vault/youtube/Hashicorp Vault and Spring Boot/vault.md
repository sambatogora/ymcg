# HashiCorp Vault & Spring Boot

> 📺 **Source :** les notes viennent de cette vidéo → [HashiCorp Vault and Spring Boot (YouTube)](https://www.youtube.com/watch?v=3uDNaBZ9VLU)

[![Vidéo](https://img.youtube.com/vi/3uDNaBZ9VLU/hqdefault.jpg)](https://www.youtube.com/watch?v=3uDNaBZ9VLU)

---

## Sommaire

- [1. Introduction](#1-introduction)
- [2. Notes](#2-notes)
- [3. Commandes utiles](#3-commandes-utiles)
- [4. Résumé](#4-résumé)

---

## 1. Introduction

*Mike Møller Nielsen (Mike's Tech Corner), environ 28 min*

**Objectif :** ne plus mettre de secrets en dur (mots de passe de base de données, clés d'API, tokens) dans `application.yml` ou dans les fichiers `.env`. On les stocke plutôt dans **HashiCorp Vault**, et Spring Boot va les lire au démarrage.

**Cas pratique montré :**
- Un service Spring Boot se connecte à une base **PostgreSQL**.
- Les identifiants de la base ne sont pas dans le code : l'application les récupère dans Vault au démarrage.
- Chaque environnement (dev, staging, prod) a ses propres valeurs dans Vault.

**Concepts abordés :**
- Comment l'application **s'authentifie** auprès de Vault.
- Les **secret backends**, c'est-à-dire les moteurs de stockage de secrets dans Vault.
- La structure de la configuration, et comment Spring consomme ces propriétés externalisées comme des propriétés normales.

**Public visé :** développeurs Java/Spring Boot, microservices, déploiements cloud et conteneurs, applications d'entreprise (finance, santé…).

## 2. Notes

### ⏱️ 00:00 — Titre de la section

- Point important
- Autre point

<!-- Exemple de capture d'écran (mettre l'image dans le dossier images/) :
![Description de la capture](images/capture-01.png)
-->

## 3. Commandes utiles

```bash
# exemple
vault server -dev
```

## 4. Résumé

> 💡 **Pourquoi Vault plutôt que des secrets en clair ?**
> - Un secret en dur peut fuiter par le dépôt Git, les logs de CI, une capture d'écran ou un fichier de config copié.
> - Les secrets sont centralisés : on peut les modifier sans toucher au code et les faire tourner régulièrement (rotation).
> - On contrôle qui y a accès et on peut **auditer** leur utilisation.
> - Une fuite accidentelle a moins de conséquences.
