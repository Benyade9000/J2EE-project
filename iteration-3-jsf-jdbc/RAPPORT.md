# Rapport — Itération 3 : JSF + JDBC

**Projet FAE 2026 — Support technique Hotline**
Équipe : _(à compléter)_ — Date : 15 décembre 2026

---

## 1. Objectif de l'itération

Cette itération remplace les servlets et les JSP écrites à la main par
**Jakarta Server Faces 4 (Mojarra)**. Les pages deviennent des vues **XHTML**
déclaratives et un **bean managé CDI** porte l'état et les actions. La
persistance reste assurée par **JDBC**, comme dans l'itération 2 : seule la
couche web change, ce qui permet de mesurer l'apport du framework.

Les deux cas d'utilisation sont conservés :

1. **Inscription** d'un client (e-mail inconnu).
2. **Stockage d'un problème technique**.

## 2. Périmètre fonctionnel

| Fonction | Vue | Action du bean |
|---|---|---|
| Saisie d'une demande | `index.xhtml` | `envoyer()` |
| Inscription | `register.xhtml` | `inscrire()` |
| Confirmation | `confirmation.xhtml` | affichage de `ticket` |
| Liste | `list.xhtml` | `initialiserListe()` |

Apports JSF :

- validation avec messages affichés sous chaque champ (`h:message`) ;
- conservation automatique des valeurs saisies en cas d'erreur ;
- libellés externalisés dans `messages.properties` / `messages_en.properties` ;
- tableau de données déclaratif (`h:dataTable`) ;
- navigation déclarative avec redirection (`?faces-redirect=true`).

## 3. Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                        Navigateur                            │
└───────────────┬──────────────────────────────────────────────┘
                │ requête JSF (GET/POST)
                ▼
┌──────────────────────────────────────────────────────────────┐
│  FacesServlet (cycle de vie JSF)                             │
│  - restauration de la vue                                    │
│  - liaison des champs aux propriétés du bean                 │
│  - validation / conversion                                   │
│  - invocation de l'action                                    │
│  - rendu de la réponse                                       │
└───────────────┬──────────────────────────────────────────────┘
                │
                ▼
┌──────────────────────────────────────────────────────────────┐
│  SupportBean  @Named @SessionScoped                          │
│  état : email, sujet, description, prenom, nom, telephone,   │
│         ticket, tickets                                      │
│  actions : envoyer(), inscrire(), chargerListe()             │
└───────────────┬──────────────────────────────────────────────┘
                │
                ▼
┌──────────────────────────────────────────────────────────────┐
│  SupportService ──► ClientDao / TicketDao ──► H2 / MySQL     │
└──────────────────────────────────────────────────────────────┘
```

**Explication.**

- `web.xml` mappe `FacesServlet` sur `*.xhtml` et déclare le listener Weld
  (CDI).
- `beans.xml` active la découverte CDI ; `faces-config.xml` déclare le
  resource bundle et les locales.
- Le bean est en portée **session** : le brouillon de demande reste
  disponible entre `index.xhtml` et `register.xhtml`.
- La validation est faite dans le bean (`validerDemande`,
  `validerInscription`) et les erreurs sont ajoutées via
  `FacesContext.addMessage` avec l'identifiant du champ.
- La couche métier est identique à l'itération 2 (JDBC transactionnel).

## 4. Schéma de navigation

```
                    ┌─────────────────┐
                    │  index.xhtml    │
                    │  (demande)      │
                    └────────┬────────┘
                             │ envoyer()
                             ▼
                  ┌─────────────────────┐
                  │ client connu ?      │
                  └───┬─────────────┬───┘
               non    │             │ oui
                      ▼             ▼
            ┌──────────────────┐  ┌──────────────────────┐
            │ register.xhtml   │  │ confirmation.xhtml   │
            │ (inscription)    │  │ (ticket créé)        │
            └────────┬─────────┘  └──────────┬───────────┘
                     │ inscrire()             │
                     └──────────┬─────────────┘
                                ▼
                     ┌──────────────────────┐
                     │ confirmation.xhtml   │
                     └──────────┬───────────┘
                                │ chargerListe()
                                ▼
                     ┌──────────────────────┐
                     │ list.xhtml           │
                     └──────────────────────┘
```

Chaque navigation est une **redirection** (`faces-redirect=true`) : l'URL
affichée correspond à la vue et un rafraîchissement ne rejoue pas l'action.

## 5. Codage et organisation

```
src/main/java/fr/hotline/i3/
  SupportBean.java       bean CDI session, validation, navigation
  SupportService.java    métier + transaction JDBC
  ClientDao.java / TicketDao.java
  Db.java                connexion + schéma
  Client.java / Ticket.java
  Launcher.java          Tomcat 10.1 + Mojarra + Weld

src/main/webapp/
  index.xhtml            formulaire de demande
  register.xhtml         formulaire d'inscription
  confirmation.xhtml     détail du ticket
  list.xhtml             tableau des demandes
  WEB-INF/web.xml        FacesServlet + listener Weld
  WEB-INF/faces-config.xml
  WEB-INF/beans.xml

src/main/resources/
  messages.properties    libellés français
  messages_en.properties libellés anglais
  db/schema.sql
```

## 6. Avantages et inconvénients

| Aspect | Avantages | Inconvénients |
|---|---|---|
| **JSF** | Vues déclaratives, composants réutilisables, validation et messages intégrés, état conservé automatiquement. | Cycle de vie complexe, erreurs parfois difficiles à diagnostiquer, courbe d'apprentissage. |
| **Bean CDI** | Injection et portées standard, code métier isolé de la vue. | Dépendance à Weld ; compréhension des portées nécessaire. |
| **XHTML** | Pas de scriptlets, balises typées, meilleure lisibilité. | Génération HTML parfois verbeuse ; identifier les champs (`form:email`) pour les messages. |
| **Resource bundle** | Internationalisation simple (fr/en). | Fichiers à maintenir, encodage des accents à surveiller. |
| **JDBC conservé** | Continuité avec l'itération 2, contrôle du SQL. | Toujours du SQL manuel et du mapping répétitif. |

**Bilan.** JSF apporte un vrai confort de développement pour les formulaires
et la validation. En revanche, la persistance JDBC reste artisanale et
l'application dépend fortement du serveur (Mojarra + Weld). L'itération 4
conserve JSF mais remplace JDBC par JPA pour supprimer le SQL manuel.

## 7. Tests réalisés

| Test | Résultat attendu | Résultat |
|---|---|---|
| E-mail inconnu + demande | `register.xhtml`, brouillon affiché | OK |
| Inscription | `confirmation.xhtml`, ticket affiché | OK |
| E-mail connu | ticket créé directement | OK |
| `list.xhtml` | tableau des demandes | OK |
| Champs vides | messages sous les champs | OK |
| Prénom non alphabétique | message d'erreur | OK |
| Téléphone non numérique | message d'erreur | OK |
| Test JUnit métier | mêmes parcours que l'itération 2 | OK |

## 8. Annexe — code source

Le code complet est reproduit en annexe du PDF généré
(`RAPPORT.pdf`) et disponible dans le dossier `iteration-3-jsf-jdbc/`.
