# Hotline — Itération 5 : Spring Boot (optionnelle)

Cinquième itération du projet FAE 2026. L'application est réécrite avec
**Spring Boot 3.4** : Spring MVC + Thymeleaf pour la couche web, Spring Data
JPA (Hibernate) pour la persistance, Jakarta Bean Validation pour les
formulaires et un serveur Tomcat embarqué fourni par le starter web.

## Fonctionnalités

1. **Inscription d'un client** : e-mail inconnu → formulaire → création du
   client et du ticket dans une transaction Spring.
2. **Stockage d'un problème technique** : ticket rattaché au client existant.

Plus : liste des demandes, confirmation, validation par annotations,
messages d'erreur par champ, CSS commun.

## Prérequis

- **JDK 17** (Spring Boot 3.4 exige Java 17 minimum).
- Aucun serveur ni base à installer (Tomcat embarqué, H2 par défaut).
- Maven fourni par le wrapper.

## Lancement

```bat
run.cmd
```

ou :

```bat
mvnw.cmd spring-boot:run
```

Autre possibilité (jar exécutable) :

```bat
mvnw.cmd -DskipTests package
java -jar target\hotline-iteration-5.jar
```

Application : **http://localhost:8085/**

## URL de l'application

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/` | Formulaire de demande |
| POST | `/support` | Traite la demande |
| GET | `/register` | Formulaire d'inscription (si brouillon en session) |
| POST | `/register` | Crée le client + le ticket |
| GET | `/confirmation/{id}` | Confirmation d'un ticket |
| GET | `/tickets` | Liste des demandes |

## Scénarios de test

### 1. Client inconnu

1. Ouvrir <http://localhost:8085/>.
2. Saisir `spring@exemple.fr`, sujet `Serveur lent`,
   description `Les réponses prennent plusieurs secondes.`
3. Redirection vers `/register`, brouillon affiché.
4. Saisir `Nadia`, `Rousseau`, `0612345678`.
5. Confirmation : `Ticket #… — OUVERT`, nom et détail.

### 2. Client connu

- Revenir à l'accueil et reposter avec le même e-mail : ticket créé
  directement.

### 3. Liste

- `Demandes` affiche les tickets triés par date décroissante ; le client est
  chargé via `@EntityGraph` (pas de `LazyInitializationException`).

### 4. Validation

- E-mail invalide → message sous le champ, formulaire conservé.
- Sujet/description vides → messages obligatoires.
- Prénom/nom non alphabétiques, téléphone non numérique → messages dédiés.

## Architecture (Spring Boot)

```
Navigateur
   │  HTTP
   ▼
DispatcherServlet / Spring MVC
   │  @GetMapping, @PostMapping, @Valid
   ▼
SupportController
   │
   ▼
SupportService (@Service, @Transactional)
   │
   ▼
ClientRepository / TicketRepository (Spring Data JPA)
   │
   ▼
Hibernate ──► H2 / MySQL
```

- `HotlineApplication` porte `@SpringBootApplication` : scan des composants,
  auto-configuration, serveur Tomcat embarqué.
- Les formulaires (`SupportForm`, `RegisterForm`) sont validés par
  `@NotBlank`, `@Email`, `@Pattern`, `@Size` ; les erreurs sont affichées par
  Thymeleaf (`th:errors`).
- `SupportService` déclare les frontières transactionnelles :
  `@Transactional` sur l'inscription (client + ticket).
- Le brouillon de demande transite par la session HTTP (`Draft`, record
  immuable).
- `application.properties` centralise le port, la base et la stratégie DDL.

## Structure du projet

```
iteration-5-spring-boot/
├─ pom.xml, run.cmd, mvnw.cmd
├─ src/main/java/fr/hotline/i5/
│  ├─ HotlineApplication.java
│  ├─ Client.java, Ticket.java            (entités JPA)
│  ├─ ClientRepository.java, TicketRepository.java
│  ├─ SupportService.java                 (métier + transactions)
│  ├─ SupportController.java              (Spring MVC)
│  ├─ SupportForm.java, RegisterForm.java (validation)
│  └─ Draft.java
├─ src/main/resources/
│  ├─ application.properties
│  ├─ static/style.css
│  └─ templates/ (fragments, index, register, confirmation, list, not-found)
└─ src/test/java/fr/hotline/i5/SupportFlowTest.java
```

## Base de données

Par défaut : H2 fichier `./data/hotline.mv.db`, mode MySQL,
`spring.jpa.hibernate.ddl-auto=update`.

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

`SupportFlowTest` (MockMvc + `@SpringBootTest`) vérifie :

- le parcours complet : demande inconnue → inscription → confirmation →
  nouvelle demande pour le même client → liste ;
- le retour au formulaire avec les erreurs de validation.

## Avantages / inconvénients

**Avantages** : configuration minimale, serveur et base prêts à l'emploi,
injection de dépendances native, transactions déclaratives, repositories
générés, validation déclarative, tests d'intégration simples, écosystème
riche, déploiement en jar autonome.

**Inconvénients** : magie de l'auto-configuration (comportements implicites),
taille du jar et temps de démarrage, dépendance à l'écosystème Spring,
courbe d'apprentissage de Spring MVC/Data, moins « transparent » qu'un
servlet pour comprendre le cycle HTTP.
