# Rapport — Itération 5 : Spring Boot (optionnelle)

**Projet FAE 2026 — Support technique Hotline**
Équipe : _(à compléter)_ — Date : 15 décembre 2026

---

## 1. Objectif de l'itération

Cette itération optionnelle réécrit l'application avec **Spring Boot 3.4**.
Elle conserve les deux cas d'utilisation (inscription, stockage d'un problème
technique) mais supprime la majeure partie de la configuration manuelle :
Spring Boot auto-configure le serveur Tomcat, Spring MVC, Thymeleaf, Spring
Data JPA et Hibernate.

L'objectif est de comparer une approche « framework intégré » aux itérations
précédentes, en particulier JSF + JPA.

## 2. Périmètre fonctionnel

| Fonction | URL | Vue Thymeleaf |
|---|---|---|
| Formulaire de demande | `GET /` | `index.html` |
| Traitement | `POST /support` | redirection |
| Inscription | `GET /register`, `POST /register` | `register.html` |
| Confirmation | `GET /confirmation/{id}` | `confirmation.html` |
| Liste | `GET /tickets` | `list.html` |

Apports :

- validation déclarative Jakarta Bean Validation (`@NotBlank`, `@Email`,
  `@Pattern`, `@Size`) ;
- messages d'erreur par champ avec `th:errors` ;
- transactions déclaratives (`@Transactional`) ;
- repositories générés par Spring Data (`findByEmailIgnoreCase`,
  `findAllByOrderByDateCreationDescIdDesc`) ;
- `@EntityGraph` pour charger le client sans `LazyInitializationException` ;
- fragments Thymeleaf pour l'en-tête et le pied de page.

## 3. Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                        Navigateur                            │
└───────────────┬──────────────────────────────────────────────┘
                │ HTTP
                ▼
┌──────────────────────────────────────────────────────────────┐
│  Tomcat embarqué + DispatcherServlet (Spring MVC)            │
└───────────────┬──────────────────────────────────────────────┘
                │ @GetMapping / @PostMapping
                ▼
┌──────────────────────────────────────────────────────────────┐
│  SupportController                                           │
│  - liaison des formulaires (SupportForm, RegisterForm)       │
│  - @Valid + BindingResult                                    │
│  - choix de la vue ou redirection                            │
└───────────────┬──────────────────────────────────────────────┘
                │
                ▼
┌──────────────────────────────────────────────────────────────┐
│  SupportService  @Service @Transactional                     │
└───────────────┬──────────────────────────────────────────────┘
                │
                ▼
┌──────────────────────────────────────────────────────────────┐
│  ClientRepository / TicketRepository (Spring Data JPA)       │
└───────────────┬──────────────────────────────────────────────┘
                │
                ▼
┌──────────────────────────────────────────────────────────────┐
│  Hibernate ──► H2 (mode MySQL) ou MySQL                      │
└──────────────────────────────────────────────────────────────┘
```

**Explication.**

- `HotlineApplication` porte `@SpringBootApplication` : composants scannés,
  auto-configuration, serveur démarré sur le port 8085.
- Le contrôleur ne fait que orchestrer : validation, appel du service,
  redirection. Il ne contient ni SQL ni HTML.
- `SupportService` porte les frontières transactionnelles ; l'inscription
  (client + ticket) est atomique.
- Les formulaires sont des objets dédiés, validés par annotations ; les
  erreurs sont automatiquement replacées dans le modèle par Spring.
- Le brouillon de demande est un `record Draft` stocké en session HTTP.
- `application.properties` centralise le port, l'URL JDBC, les identifiants
  et la stratégie DDL ; les variables d'environnement `HOTLINE_DB_*`
  permettent de basculer sur MySQL.

## 4. Schéma de navigation

```
                    ┌─────────────────┐
                    │  GET /          │
                    │  (demande)      │
                    └────────┬────────┘
                             │ POST /support
                             ▼
                  ┌─────────────────────┐
                  │ validation OK ?     │
                  └───┬─────────────┬───┘
              non     │             │ oui
                      ▼             ▼
              ┌──────────────┐  ┌───────────────────────┐
              │ GET / (erreurs)│ │ client connu ?        │
              └──────────────┘  └───┬───────────────┬───┘
                                non │               │ oui
                                    ▼               ▼
                        ┌──────────────────┐  ┌──────────────────────┐
                        │ GET/POST         │  │ GET /confirmation/{id}│
                        │ /register        │  │ (ticket créé)        │
                        └────────┬─────────┘  └──────────┬───────────┘
                                 │ POST /register        │
                                 └──────────┬────────────┘
                                            ▼
                                 ┌──────────────────────┐
                                 │ GET /confirmation/{id}│
                                 └──────────┬───────────┘
                                            │
                                            ▼
                                 ┌──────────────────────┐
                                 │ GET /tickets         │
                                 └──────────────────────┘
```

## 5. Codage et organisation

```
src/main/java/fr/hotline/i5/
  HotlineApplication.java   @SpringBootApplication
  Client.java, Ticket.java  entités JPA
  ClientRepository.java     findByEmailIgnoreCase
  TicketRepository.java     @EntityGraph + tri par date
  SupportService.java       métier + @Transactional
  SupportController.java    Spring MVC
  SupportForm.java          validation de la demande
  RegisterForm.java         validation de l'inscription
  Draft.java                brouillon en session

src/main/resources/
  application.properties    port, datasource, JPA
  templates/                fragments + 5 vues Thymeleaf
  static/style.css

src/test/java/fr/hotline/i5/SupportFlowTest.java
```

## 6. Avantages et inconvénients

| Aspect | Avantages | Inconvénients |
|---|---|---|
| **Spring Boot** | Configuration minimale, serveur et base prêts, démarrage en une commande. | Auto-configuration opaque, jar volumineux, temps de démarrage. |
| **Spring MVC** | Contrôleurs simples, binding automatique, validation déclarative, tests MockMvc. | Courbe d'apprentissage des annotations et du modèle de requête. |
| **Thymeleaf** | Templates HTML naturels, fragments, expressions lisibles. | Moins riche que JSF pour les composants complexes ; erreurs de template parfois tardives. |
| **Spring Data JPA** | Repositories sans implémentation, requêtes dérivées, `@EntityGraph`. | Requêtes générées parfois surprenantes, moins de contrôle fin qu'en JPQL. |
| **Dépendance au framework** | Écosystème unifié, documentation abondante. | Verrouillage technologique, mise à jour de version à suivre. |

**Bilan.** Spring Boot est l'itération la plus concise : moins de
configuration, moins de code de plomberie, tests d'intégration simples. Elle
illustre la tendance actuelle des applications Jakarta EE. En contrepartie,
elle masque davantage le fonctionnement interne et ajoute une dépendance
forte à l'écosystème Spring.

## 7. Tests réalisés

| Test | Résultat attendu | Résultat |
|---|---|---|
| E-mail inconnu | redirection `/register` | OK |
| Inscription | client + ticket créés, redirection confirmation | OK |
| Confirmation | nom, sujet, date affichés | OK |
| E-mail connu | ticket créé directement | OK |
| `GET /tickets` | deux demandes listées | OK |
| Formulaire invalide | retour à la vue avec erreurs de champ | OK |
| `SupportFlowTest` (MockMvc) | parcours complet + validation | OK |
| CSS | `/style.css` servi (200) | OK |

## 8. Annexe — code source

Le code complet est reproduit en annexe du PDF généré
(`RAPPORT.pdf`) et disponible dans le dossier `iteration-5-spring-boot/`.
