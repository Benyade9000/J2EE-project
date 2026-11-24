# Hotline — Itération 1 : JSP + JDBC (MVC 1)

Application de support technique du projet FAE 2026. Cette itération est la
première version du projet : **uniquement des pages JSP** (modèle 1 / MVC 1)
et un accès direct à la base via **JDBC**.

## Fonctionnalités

Deux cas d'utilisation imposés par le sujet :

1. **Inscription d'un client** : un visiteur saisit son e-mail ; s'il est
   inconnu, il complète nom, prénom et téléphone, puis son compte est créé.
2. **Stockage d'un problème technique** : une demande (sujet + description)
   est enregistrée dans la table `tickets`, rattachée au client.

Fonctions complémentaires : liste de toutes les demandes, page de détail d'un
ticket, validation des saisies, échappement HTML systématique.

## Prérequis

- **JDK 17** (`java -version` doit afficher 17.x).
- Aucun serveur à installer : Tomcat 10.1 est lancé en mode embarqué.
- Aucune base à installer : H2 est utilisé par défaut (fichier local).
- Maven est fourni par le wrapper (`mvnw.cmd` / `./mvnw`).

## Lancement

### Windows

```bat
run.cmd
```

ou manuellement :

```bat
mvnw.cmd -DskipTests compile exec:java
```

### Linux / macOS

```bash
./mvnw -DskipTests compile exec:java
```

L'application écoute sur **http://localhost:8081/**.

Pour arrêter : `Ctrl+C` dans le terminal.

## Scénarios de test

### 1. Première demande (client inconnu)

1. Ouvrir <http://localhost:8081/>.
2. Saisir `alice@exemple.fr`, sujet `Imprimante HS`,
   description `L'imprimante ne répond plus`.
3. Valider : la page **Créer votre compte client** s'affiche avec le
   brouillon de la demande.
4. Saisir prénom `Alice`, nom `Martin`, téléphone `0611223344`.
5. Valider : la page de confirmation affiche `Ticket #… — OUVERT`,
   le nom du client et le détail de la demande.

### 2. Deuxième demande (client connu)

1. Revenir au formulaire d'accueil.
2. Saisir à nouveau `alice@exemple.fr` avec un autre sujet.
3. La demande est enregistrée directement, sans repasser par l'inscription.

### 3. Consultation

- `Demandes` affiche tous les tickets, le plus récent en premier.
- `Detail` ouvre la page de confirmation d'un ticket existant.

### 4. Validation

- E-mail vide ou mal formé → message d'erreur, saisie conservée.
- Prénom/nom non alphabétiques → message d'erreur.
- Téléphone non numérique → message d'erreur.

## Architecture (MVC 1)

```
Navigateur
   │  GET/POST
   ▼
Pages JSP  ──────────────►  DAO JDBC  ──────────►  H2 / MySQL
(index, submit, register,   (ClientDao,            (tables clients,
 register-submit,            TicketDao)             tickets)
 confirmation, list)
```

- Les JSP contiennent à la fois la présentation et le traitement des
  paramètres (`request.getParameter`), d'où le nom **modèle 1**.
- Les DAO centralisent le SQL et les transactions simples.
- `Db` initialise le schéma à partir de `src/main/resources/db/schema.sql`.

## Structure du projet

```
iteration-1-jsp-jdbc/
├─ pom.xml
├─ run.cmd
├─ mvnw / mvnw.cmd
├─ src/main/java/fr/hotline/i1/
│  ├─ Db.java, Client.java, Ticket.java
│  ├─ ClientDao.java, TicketDao.java
│  ├─ Validation.java, Html.java
│  └─ Launcher.java            (Tomcat 10.1 embarqué)
├─ src/main/resources/db/schema.sql
├─ src/main/webapp/
│  ├─ index.jsp, submit.jsp
│  ├─ register.jsp, register-submit.jsp
│  ├─ confirmation.jsp, list.jsp
│  ├─ includes/ (header, footer)
│  ├─ static/style.css
│  └─ WEB-INF/web.xml
└─ src/test/java/fr/hotline/i1/HotlineDaoTest.java
```

## Base de données

Par défaut : H2 en mode MySQL, fichier `./data/hotline.mv.db`, créé
automatiquement.

Pour utiliser **MySQL** (rendu, machine du professeur) :

```bat
set HOTLINE_DB_URL=jdbc:mysql://localhost:3306/hotline?useSSL=false&serverTimezone=UTC
set HOTLINE_DB_USER=root
set HOTLINE_DB_PASSWORD=secret
run.cmd
```

Le schéma `clients` / `tickets` est créé automatiquement au premier accès.

## Tests automatisés

```bat
mvnw.cmd test
```

Le test `HotlineDaoTest` vérifie la création d'un client, la création d'un
ticket et la recherche par e-mail sur une base H2 en mémoire.

## Limites de cette itération

- Logique métier et présentation mélangées dans les JSP.
- Pas de contrôleur unique : chaque page décide de la navigation.
- Duplication des contrôles de saisie et des accès `request`.
- Transactions gérées à la main, page par page.

Ces limites motivent l'itération 2 (servlet + JSP + JDBC, MVC 2).
