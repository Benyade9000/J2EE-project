# Rapport — Itération 1 : JSP + JDBC (modèle 1)

**Projet FAE 2026 — Support technique Hotline**
Équipe : _(à compléter)_ — Date : 15 décembre 2026

---

## 1. Objectif de l'itération

Cette première itération construit une application web de **support
technique** avec la technologie la plus directe du cours : des **pages JSP**
qui contiennent la présentation et le traitement, et **JDBC** pour parler à la
base de données. C'est l'application du **modèle 1** (MVC 1) : le navigateur
appelle une JSP, la JSP lit les paramètres, interroge la base et produit le
HTML suivant.

Deux cas d'utilisation sont imposés par le sujet :

1. **Inscription sur le site** : un visiteur saisit son adresse e-mail ; si
   elle est inconnue, il fournit nom, prénom et téléphone et devient client.
2. **Stockage d'un problème technique** : la demande (sujet + description)
   est enregistrée et rattachée au client.

## 2. Périmètre fonctionnel réalisé

| Fonction | Page | Description |
|---|---|---|
| Saisie d'une demande | `index.jsp` | E-mail, sujet, description |
| Traitement | `submit.jsp` | Validation, recherche du client |
| Inscription | `register.jsp` | Nom, prénom, téléphone |
| Enregistrement | `register-submit.jsp` | Création client + ticket |
| Confirmation | `confirmation.jsp` | Détail du ticket créé |
| Consultation | `list.jsp` | Tous les tickets, triés par date |

Fonctions transverses : validation des champs (e-mail, nom alphabétique,
téléphone numérique, longueurs maximales), échappement HTML de toute valeur
affichée, brouillon de demande conservé en session pendant l'inscription.

## 3. Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                        Navigateur                            │
└───────────────┬──────────────────────────────────────────────┘
                │ GET / POST
                ▼
┌──────────────────────────────────────────────────────────────┐
│  Couche vue + contrôleur (JSP)                               │
│  index.jsp → submit.jsp → register.jsp → register-submit.jsp │
│            ↘ confirmation.jsp ← list.jsp                     │
└───────────────┬──────────────────────────────────────────────┘
                │ appels Java
                ▼
┌──────────────────────────────────────────────────────────────┐
│  Couche persistance (DAO JDBC)                               │
│  ClientDao        TicketDao        Db (connexion + schéma)   │
└───────────────┬──────────────────────────────────────────────┘
                │ SQL
                ▼
┌──────────────────────────────────────────────────────────────┐
│  Base de données : H2 (mode MySQL) ou MySQL                  │
│  tables clients (id, email, nom, prenom, telephone)          │
│         tickets (id, client_id, sujet, description, ...)     │
└──────────────────────────────────────────────────────────────┘
```

**Explication.** Les JSP jouent à la fois le rôle de **vue** (HTML) et de
**contrôleur** (lecture des paramètres, décisions de navigation). Les classes
`ClientDao` et `TicketDao` isolent le SQL ; `Db` centralise l'URL JDBC,
le chargement du pilote et la création du schéma. Le modèle est donc
« modèle 1 » : pas de servlet intermédiaire.

**Choix techniques.**

- `PreparedStatement` partout : protection contre l'injection SQL.
- Clés générées récupérées via `RETURN_GENERATED_KEYS`.
- H2 en mode MySQL par défaut pour que le même SQL fonctionne sur MySQL.
- Tomcat 10.1 embarqué : lancement par `run.cmd`, aucun serveur à installer.
- `Html.escape` appliqué à chaque valeur affichée (protection XSS).

## 4. Schéma de navigation

```
                    ┌──────────────┐
                    │  index.jsp   │
                    │ (nouvelle    │
                    │  demande)    │
                    └──────┬───────┘
                           │ POST submit.jsp
                           ▼
                  ┌─────────────────┐
                  │ client inconnu? │
                  └───┬─────────┬───┘
                 oui  │         │ non
                      ▼         ▼
             ┌─────────────┐  ┌──────────────────┐
             │ register.jsp│  │ confirmation.jsp │
             │ (inscription)│ │ (ticket créé)    │
             └──────┬──────┘  └────────┬─────────┘
                    │ POST             │
                    │ register-submit  │
                    ▼                  │
             ┌──────────────────┐      │
             │ confirmation.jsp │◄─────┘
             └────────┬─────────┘
                      │
                      ▼
                ┌──────────┐
                │ list.jsp │
                └──────────┘
```

Les pages `includes/header.jsp` et `includes/footer.jsp` fournissent
l'en-tête (navigation) et le pied de page communs.

## 5. Codage et organisation

```
src/main/java/fr/hotline/i1/
  Db.java            URL JDBC, pilote, initialisation du schéma
  Client.java        JavaBean client
  Ticket.java        JavaBean ticket (+ getters d'affichage)
  ClientDao.java     find/create client
  TicketDao.java     create/find/findAll ticket
  Validation.java    règles de validation réutilisables
  Html.java          échappement HTML
  Launcher.java      Tomcat 10.1 embarqué
src/main/webapp/
  index.jsp, submit.jsp, register.jsp, register-submit.jsp,
  confirmation.jsp, list.jsp, includes/, static/
```

Le schéma SQL est dans `src/main/resources/db/schema.sql` et est exécuté au
premier accès. Le code complet est fourni en **annexe** de ce rapport et dans
le dossier `iteration-1-jsp-jdbc/`.

## 6. Avantages et inconvénients

| Aspect | Avantages | Inconvénients |
|---|---|---|
| **Modèle 1 (JSP)** | Très rapide à mettre en place, peu de fichiers, compréhension immédiate du flux HTTP. | Présentation et logique mélangées ; les JSP deviennent vite illisibles ; duplication du contrôle des paramètres. |
| **JDBC direct** | Contrôle total du SQL, aucune couche cachée, performant. | SQL dispersé, mapping manuel, transactions gérées à la main, code répétitif. |
| **JSP + JavaBeans** | Réutilisation simple des objets métier, compatibilité Tomcat standard. | Pas d'injection de dépendances, pas de cycle de vie managé. |
| **Tomcat embarqué** | Aucune installation, version maîtrisée, lancement en une commande. | Dépendance à la configuration du projet, déploiement externe à refaire. |
| **H2 / MySQL** | Démo sans installation ; bascule MySQL par variables d'environnement. | Deux dialectes à tester ; H2 n'est pas la base de production. |

**Bilan.** L'itération 1 remplit le contrat fonctionnel mais montre
rapidement ses limites : chaque page décide de la navigation, la validation
est dupliquée et le HTML est construit au milieu du Java. C'est précisément
ce que l'itération 2 corrige en introduisant une servlet Contrôleur.

## 7. Tests réalisés

| Test | Résultat attendu | Résultat |
|---|---|---|
| E-mail inconnu + demande | redirection vers l'inscription | OK |
| Inscription complète | ticket créé et affiché | OK |
| E-mail connu + nouvelle demande | ticket créé sans inscription | OK |
| Liste des demandes | tickets triés, client affiché | OK |
| E-mail invalide | message d'erreur, valeurs conservées | OK |
| Nom non alphabétique | message d'erreur | OK |
| Téléphone non numérique | message d'erreur | OK |
| Test JUnit `HotlineDaoTest` | client + ticket créés, recherche OK | OK |

## 8. Annexe — code source

Le code complet est reproduit en annexe du PDF généré
(`RAPPORT.pdf`) et disponible dans le dossier `iteration-1-jsp-jdbc/`.
