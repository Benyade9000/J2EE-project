# Rapport — Itération 2 : Servlet + JSP + JDBC (modèle 2)

**Projet FAE 2026 — Support technique Hotline**
Équipe : _(à compléter)_ — Date : 15 décembre 2026

> Cette itération est rendue **individuellement**, conformément au sujet.

---

## 1. Objectif de l'itération

L'itération 2 conserve JDBC mais réorganise l'application selon le
**modèle 2 (MVC 2)** : une **servlet unique** reçoit toutes les requêtes,
valide les données, appelle la couche métier, puis choisit la **JSP** à
afficher. Les JSP ne contiennent plus de logique de navigation et sont
placées sous `WEB-INF/views`, donc inaccessibles directement.

Les deux cas d'utilisation restent :

1. **Inscription** d'un nouveau client (e-mail inconnu).
2. **Stockage d'un problème technique** (ticket rattaché au client).

## 2. Périmètre fonctionnel

| Fonction | URL | Vue |
|---|---|---|
| Formulaire de demande | `GET /support?action=new` | `index.jsp` |
| Traitement de la demande | `POST /support` (`action=submit`) | redirection |
| Formulaire d'inscription | `GET /support?action=register` | `register.jsp` |
| Création client + ticket | `POST /support` (`action=registerSubmit`) | redirection |
| Détail d'un ticket | `GET /support?action=detail&id=…` | `confirmation.jsp` |
| Liste | `GET /support?action=list` | `list.jsp` |

Améliorations par rapport à l'itération 1 :

- validation centralisée dans `Validation` et appelée par la servlet ;
- **transaction unique** pour l'inscription : le client et le ticket sont
  créés ensemble, avec rollback en cas d'erreur ;
- brouillon de demande porté par un objet `Draft` en session ;
- pages d'erreur dédiées (`not-found.jsp`) ;
- vues protégées sous `WEB-INF/views`.

## 3. Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                        Navigateur                            │
└───────────────┬──────────────────────────────────────────────┘
                │ /support?action=…
                ▼
┌──────────────────────────────────────────────────────────────┐
│  Contrôleur : SupportServlet                                 │
│  - lit action, paramètres                                    │
│  - valide (Validation)                                       │
│  - appelle SupportService                                    │
│  - forward ou redirect vers la vue                           │
└───────────────┬──────────────────────────────────────────────┘
                │
                ├──────────────► Vues JSP (/WEB-INF/views)
                │                 index, register, confirmation,
                │                 list, not-found
                ▼
┌──────────────────────────────────────────────────────────────┐
│  Métier : SupportService                                     │
│  - findClient, createTicket                                  │
│  - registerAndCreateTicket : transaction JDBC                │
└───────────────┬──────────────────────────────────────────────┘
                │
                ▼
┌──────────────────────────────────────────────────────────────┐
│  Persistance : ClientDao / TicketDao                         │
└───────────────┬──────────────────────────────────────────────┘
                │ SQL
                ▼
┌──────────────────────────────────────────────────────────────┐
│  H2 (mode MySQL) ou MySQL                                    │
└──────────────────────────────────────────────────────────────┘
```

**Explication.**

- La servlet est mappée sur `/support` dans `web.xml` et traite GET et POST
  dans une méthode `handle` commune.
- Le paramètre `action` joue le rôle de routeur (`switch`).
- `SupportService.registerAndCreateTicket` ouvre **une seule connexion**,
  passe en `autoCommit=false`, crée le client si besoin et le ticket, puis
  commit ; toute exception déclenche un rollback.
- Les JSP reçoivent des objets déjà préparés (`ticket`, `tickets`, `draft`)
  et ne font plus que de l'affichage.

## 4. Schéma de navigation

```
                    ┌────────────────────────┐
                    │ /support?action=new    │
                    │ (formulaire demande)   │
                    └───────────┬────────────┘
                                │ POST action=submit
                                ▼
                     ┌──────────────────────┐
                     │ validation + client  │
                     │ existe ?             │
                     └────┬─────────────┬───┘
                    non   │             │ oui
                          ▼             ▼
             ┌─────────────────────┐  ┌──────────────────────────┐
             │ action=register     │  │ detail&id=…              │
             │ (inscription)       │  │ (confirmation du ticket) │
             └──────────┬──────────┘  └────────────┬─────────────┘
                        │ POST registerSubmit       │
                        ▼                          │
             ┌─────────────────────┐               │
             │ detail&id=…         │◄──────────────┘
             │ (confirmation)      │
             └──────────┬──────────┘
                        │
                        ▼
             ┌─────────────────────┐
             │ action=list         │
             │ (liste des tickets) │
             └─────────────────────┘
```

Toutes les flèches passent par la servlet : aucune JSP n'est appelée
directement par le navigateur.

## 5. Codage et organisation

```
src/main/java/fr/hotline/i2/
  SupportServlet.java    contrôleur unique
  SupportService.java    métier + transaction
  ClientDao.java         accès table clients
  TicketDao.java         accès table tickets (jointure client)
  Draft.java             brouillon sérialisable en session
  Validation.java        règles de validation
  Html.java              échappement HTML
  Db.java                connexion + schéma
  Client.java, Ticket.java
  Launcher.java          Tomcat 10.1 embarqué
src/main/webapp/
  index.jsp              redirection vers /support
  WEB-INF/web.xml        mapping de la servlet
  WEB-INF/views/         vues protégées + includes
  static/style.css
```

## 6. Avantages et inconvénients

| Aspect | Avantages | Inconvénients |
|---|---|---|
| **MVC 2** | Séparation claire contrôleur / vues / persistance ; vues protégées ; navigation centralisée. | Une servlet unique devient un gros `switch` si l'application grandit. |
| **Servlet** | Contrôle précis du cycle HTTP, aucune magie, standard Jakarta EE. | Code verbeux (lecture des paramètres, forward, gestion d'erreurs). |
| **JSP en vue** | HTML lisible, réutilisation par `jsp:include`. | Scriptlets encore présents pour l'affichage conditionnel ; pas de validation intégrée. |
| **JDBC + transaction** | Contrôle total, rollback explicite, compréhension du transactionnel. | SQL manuel, mapping répétitif, pas d'injection de dépendances. |
| **Session HTTP** | Brouillon conservé sans paramètres cachés. | Session à nettoyer, comportement différent si cookies désactivés. |

**Bilan.** Le modèle 2 apporte la séparation attendue et corrige les défauts
majeurs du modèle 1. Il reste cependant artisanal : le contrôleur et les DAO
sont instanciés à la main, la validation est écrite en Java, et tout le SQL
est manuel. L'itération 3 remplace la couche vue par JSF ; l'itération 4
remplace JDBC par JPA.

## 7. Tests réalisés

| Test | Résultat attendu | Résultat |
|---|---|---|
| Demande avec e-mail inconnu | redirection `/support?action=register` | OK |
| Inscription | redirection vers `detail&id=…` | OK |
| Confirmation | ticket, client, sujet affichés | OK |
| E-mail connu | ticket créé directement | OK |
| Liste | deux tickets visibles | OK |
| Champ invalide | retour au formulaire + message | OK |
| Test JUnit `SupportServiceTest` | inscription + 2 tickets, client inconnu refusé | OK |

## 8. Annexe — code source

Le code complet est reproduit en annexe du PDF généré
(`RAPPORT.pdf`) et disponible dans le dossier
`iteration-2-servlet-jsp-jdbc/`.
