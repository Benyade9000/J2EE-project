# Hotline — Itération 2 : Servlet + JSP + JDBC (MVC 2)

Deuxième itération du projet FAE 2026. L'application passe du modèle 1 au
**modèle 2 (MVC 2)** : une servlet unique joue le rôle de contrôleur, les JSP
sont cantonnées à la présentation et JDBC reste la couche de persistance.

> Conformément au sujet, cette itération est un **travail individuel**.

## Fonctionnalités

1. **Inscription** : e-mail inconnu → formulaire d'inscription → création du
   client et du ticket dans la même transaction.
2. **Stockage d'un problème technique** : e-mail connu → ticket créé
   directement.

Plus : liste des demandes, détail d'un ticket, validation centralisée,
échappement HTML.

## Prérequis

- **JDK 17**.
- Aucun serveur ni base à installer (Tomcat 10.1 embarqué, H2 par défaut).
- Maven fourni par le wrapper.

## Lancement

```bat
run.cmd
```

ou :

```bat
mvnw.cmd -DskipTests compile exec:java
```

Application : **http://localhost:8082/support**

(Linux/macOS : `./mvnw -DskipTests compile exec:java`.)

## Points d'entrée (contrôleur)

Toutes les requêtes passent par la servlet `/support` :

| Action | URL | Rôle |
|---|---|---|
| `new` | `GET /support?action=new` | Formulaire de demande |
| `submit` | `POST /support` (`action=submit`) | Valide et traite la demande |
| `register` | `GET /support?action=register` | Formulaire d'inscription |
| `registerSubmit` | `POST /support` (`action=registerSubmit`) | Crée client + ticket |
| `detail` | `GET /support?action=detail&id=…` | Détail d'un ticket |
| `list` | `GET /support?action=list` | Liste des demandes |

## Scénarios de test

### 1. Client inconnu

1. Ouvrir <http://localhost:8082/support>.
2. Saisir `claire@exemple.fr`, sujet `Écran bleu`, description libre.
3. La servlet redirige vers `/support?action=register`.
4. Saisir `Claire`, `Petit`, `0699887766`.
5. Confirmation : `Ticket #… — OUVERT`, nom et détail affichés.

### 2. Client connu

1. Revenir à `Nouvelle demande`.
2. Reposter avec `claire@exemple.fr` : le ticket est créé directement.

### 3. Liste et détail

- `Demandes` liste les tickets par date décroissante.
- `Detail` ouvre la confirmation du ticket.

### 4. Validation

- E-mail obligatoire et bien formé.
- Nom/prénom alphabétiques, téléphone numérique.
- En cas d'erreur : retour sur la même vue avec les valeurs conservées.

## Architecture (MVC 2)

```
Navigateur
   │  /support?action=…
   ▼
SupportServlet (contrôleur unique)
   │  valide, choisit la vue
   ├──────────────► SupportService (transactions)
   │                     │
   │                     ▼
   │                ClientDao / TicketDao ──► H2 / MySQL
   ▼
JSP sous /WEB-INF/views (vues protégées)
```

- La servlet ne produit plus de HTML : elle forward vers une JSP.
- Les JSP sont sous `WEB-INF/views` : elles ne sont pas accessibles
  directement par URL.
- `SupportService` ouvre une connexion, désactive l'auto-commit, crée le
  client et le ticket, puis commit ou rollback.

## Structure du projet

```
iteration-2-servlet-jsp-jdbc/
├─ pom.xml, run.cmd, mvnw.cmd
├─ src/main/java/fr/hotline/i2/
│  ├─ SupportServlet.java      (contrôleur)
│  ├─ SupportService.java      (métier + transactions)
│  ├─ ClientDao.java, TicketDao.java, Db.java
│  ├─ Client.java, Ticket.java, Draft.java
│  ├─ Validation.java, Html.java
│  └─ Launcher.java
├─ src/main/webapp/
│  ├─ index.jsp                (redirection vers /support)
│  ├─ WEB-INF/web.xml          (mapping /support)
│  ├─ WEB-INF/views/           (index, register, confirmation, list, not-found)
│  └─ static/style.css
└─ src/test/java/fr/hotline/i2/SupportServiceTest.java
```

## Base de données

H2 fichier par défaut : `./data/hotline.mv.db`.

MySQL :

```bat
set HOTLINE_DB_URL=jdbc:mysql://localhost:3306/hotline?useSSL=false&serverTimezone=UTC
set HOTLINE_DB_USER=root
set HOTLINE_DB_PASSWORD=secret
run.cmd
```

## Tests automatisés

```bat
mvnw.cmd test
```

`SupportServiceTest` vérifie :

- inscription + création du ticket dans une transaction ;
- création d'une seconde demande pour un client existant ;
- refus d'une demande pour un client inconnu.

## Avantages / inconvénients

**Avantages** : séparation nette contrôleur / vues / persistance, validation
centralisée, transactions maîtrisées, vues non accessibles directement.

**Inconvénients** : servlet unique qui grossit vite (`switch` d'actions),
mélange JDBC/SQL et logique métier, pas d'injection de dépendances, navigation
codée en dur dans les JSP. L'itération 3 remplace la couche vue par JSF.
