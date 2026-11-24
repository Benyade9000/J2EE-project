# Hotline — Itération 4 : JSF + JPA

Quatrième itération du projet FAE 2026. L'interface reste en **JSF 4**
(Mojarra + Weld) mais la couche de persistance passe de JDBC à **JPA 3.1 avec
Hibernate 6.4**. Les entités `Client` et `Ticket` sont mappées avec
`@Entity`, `@ManyToOne`, `@OneToMany`.

## Fonctionnalités

1. **Inscription d'un client** : création du client et du ticket dans une
   même transaction JPA.
2. **Stockage d'un problème technique** : ticket rattaché à un client existant.

Plus : liste des demandes avec jointure (`join fetch`), page de confirmation,
validation JSF, messages d'erreur par champ.

## Prérequis

- **JDK 17**.
- Aucun serveur ni base à installer (Tomcat 10.1 embarqué, H2 par défaut).
- Maven fourni par le wrapper.

## Lancement

```bat
run.cmd
```

`run.cmd` construit d'abord le **WAR explosé** (`target/hotline-iteration-4`),
puis démarre Tomcat dessus.

```bat
mvnw.cmd -DskipTests package
mvnw.cmd -q exec:java
```

Application : **http://localhost:8084/index.xhtml**

> Pourquoi un WAR explosé ? Hibernate doit charger les classes d'entités avec
> le même classloader que l'application web. Déployer le répertoire
> `target/hotline-iteration-4` évite le conflit de classloaders qui provoque
> `HHH000122: IllegalArgumentException ... getter method of property: id`.

## Scénarios de test

### 1. Client inconnu

1. Ouvrir <http://localhost:8084/index.xhtml>.
2. Saisir `jpa@exemple.fr`, sujet `Base lente`, description libre.
3. Le formulaire d'inscription s'affiche (brouillon conservé).
4. Saisir `Léa`, `Moreau`, `0755667788`.
5. Confirmation : `Ticket #… — OUVERT`, nom, sujet, date.

### 2. Client connu

- Revenir à l'accueil et reposter avec le même e-mail : ticket créé
  directement.

### 3. Liste

- `Demandes` affiche le tableau trié par date décroissante. La requête JPQL
  `join fetch t.client` charge les clients en une seule requête.

### 4. Validation

- Champs vides / nom non alphabétique / téléphone non numérique → messages
  affichés à côté des champs, valeurs conservées.

## Architecture (JSF + JPA)

```
Navigateur
   │
   ▼
FacesServlet (JSF)
   │
   ▼
SupportBean (@Named @SessionScoped)
   │  envoyer() / inscrire() / chargerListe()
   ▼
SupportJpaController
   │  EntityManager + EntityTransaction
   ▼
Entités JPA (Client, Ticket) ──► Hibernate ──► H2 / MySQL
```

- `META-INF/persistence.xml` déclare l'unité `hotlinePU`
  (`RESOURCE_LOCAL`, provider Hibernate, `hbm2ddl.auto=update`).
- `Jpa` fabrique un `EntityManagerFactory` unique et permet de surcharger
  l'URL/utilisateur/mot de passe par variables d'environnement.
- Chaque opération métier ouvre un `EntityManager`, démarre une transaction,
  commit ou rollback, puis ferme l'`EntityManager`.
- Les getters dérivés (`getClientComplet`, `getDateCreationAffichee`) sont
  marqués `@Transient` : ce ne sont pas des colonnes.

## Structure du projet

```
iteration-4-jsf-jpa/
├─ pom.xml, run.cmd, mvnw.cmd
├─ src/main/java/fr/hotline/i4/
│  ├─ Client.java, Ticket.java          (entités JPA)
│  ├─ SupportJpaController.java         (couche JPA)
│  ├─ Jpa.java                          (EntityManagerFactory)
│  ├─ SupportBean.java                  (bean JSF)
│  └─ Launcher.java                     (Tomcat + WAR explosé)
├─ src/main/resources/
│  ├─ META-INF/persistence.xml
│  └─ messages.properties, messages_en.properties
├─ src/main/webapp/ (index, register, confirmation, list + WEB-INF)
└─ src/test/java/fr/hotline/i4/JpaSmokeTest.java
```

## Base de données

Valeurs par défaut dans `persistence.xml` : H2 fichier
`./data/hotline.mv.db`, mode MySQL, `ddl-auto=update`.

MySQL :

```bat
set HOTLINE_DB_URL=jdbc:mysql://localhost:3306/hotline?useSSL=false&serverTimezone=UTC
set HOTLINE_DB_USER=root
set HOTLINE_DB_PASSWORD=secret
run.cmd
```

`Jpa` détecte le préfixe `jdbc:mysql` et sélectionne le pilote MySQL.

## Tests automatisés

```bat
mvnw.cmd test
```

`JpaSmokeTest` démarre l'unité de persistance sur H2 mémoire, enregistre un
client et un ticket, puis vérifie les identifiants générés.

## Avantages / inconvénients

**Avantages** : plus de SQL manuel, mapping objet/relationnel déclaratif,
transactions et clés générées gérées par JPA, chargement des relations
(`join fetch`), code plus portable entre H2 et MySQL, entités réutilisables.

**Inconvénients** : configuration plus lourde (`persistence.xml`, provider,
classloaders), cycle de vie des entités et `LazyInitializationException` à
maîtriser, requêtes parfois moins lisibles que du SQL, temps de démarrage plus
long. Spring Boot (itération 5) supprime la majeure partie de cette
configuration.
