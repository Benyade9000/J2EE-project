# Rapport — Itération 4 : JSF + JPA

**Projet FAE 2026 — Support technique Hotline**
Équipe : _(à compléter)_ — Date : 15 décembre 2026

---

## 1. Objectif de l'itération

L'interface reste en **JSF 4** mais la persistance passe de JDBC à **JPA 3.1
avec Hibernate 6.4**. Les tables `clients` et `tickets` deviennent des
**entités** annotées, et les opérations passent par un `EntityManager` et des
transactions JPA. L'objectif est de supprimer le SQL manuel tout en gardant
les mêmes cas d'utilisation.

Cas d'utilisation :

1. **Inscription** d'un client.
2. **Stockage d'un problème technique**.

## 2. Périmètre fonctionnel

Identique à l'itération 3, avec une couche de persistance réécrite :

| Fonction | Vue | Couche JPA |
|---|---|---|
| Demande | `index.xhtml` | `findClient`, `createTicket` |
| Inscription | `register.xhtml` | `registerAndCreateTicket` |
| Confirmation | `confirmation.xhtml` | entité `Ticket` |
| Liste | `list.xhtml` | `findAllTickets` (JPQL + join fetch) |

## 3. Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                        Navigateur                            │
└───────────────┬──────────────────────────────────────────────┘
                │
                ▼
┌──────────────────────────────────────────────────────────────┐
│  FacesServlet + SupportBean (@Named @SessionScoped)          │
│  validation, navigation, état du formulaire                  │
└───────────────┬──────────────────────────────────────────────┘
                │
                ▼
┌──────────────────────────────────────────────────────────────┐
│  SupportJpaController                                        │
│  - ouvre un EntityManager                                    │
│  - begin / commit / rollback                                 │
│  - persist, requêtes JPQL                                    │
└───────────────┬──────────────────────────────────────────────┘
                │ JPA
                ▼
┌──────────────────────────────────────────────────────────────┐
│  Entités Client et Ticket                                    │
│  @Entity @Table @Id @GeneratedValue @ManyToOne @OneToMany    │
└───────────────┬──────────────────────────────────────────────┘
                │ Hibernate 6.4
                ▼
┌──────────────────────────────────────────────────────────────┐
│  H2 (mode MySQL) ou MySQL                                    │
└──────────────────────────────────────────────────────────────┘
```

**Explication.**

- `META-INF/persistence.xml` définit l'unité `hotlinePU`
  (`RESOURCE_LOCAL`, provider Hibernate, `hbm2ddl.auto=update`).
- `Jpa` construit un `EntityManagerFactory` unique et permet de surcharger
  l'URL JDBC par variables d'environnement (`HOTLINE_DB_URL`, etc.).
- `SupportJpaController` encapsule chaque opération dans une transaction :
  `begin`, travail, `commit`, sinon `rollback`, puis `close`.
- Les relations : `Ticket` a un `@ManyToOne` vers `Client` ; `Client` a un
  `@OneToMany(mappedBy="client")`.
- Les propriétés calculées (`getClientComplet`, `getDateCreationAffichee`)
  sont marquées `@Transient` pour ne pas devenir des colonnes.

**Point technique important — classloaders.** Avec un serveur embarqué, si
Hibernate est chargé par le classloader système et les entités par le
classloader web, Hibernate ne retrouve pas les getters (`HHH000122`). La
solution retenue est de **déployer le WAR explosé** `target/hotline-iteration-4`
afin que les entités, Hibernate et l'application partagent le même
classloader. `run.cmd` construit le WAR puis lance Tomcat dessus.

## 4. Schéma de navigation

```
                    ┌─────────────────┐
                    │  index.xhtml    │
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

La navigation est inchangée par rapport à l'itération 3 : seule la
persistance évolue, ce qui illustre l'intérêt de la séparation des couches.

## 5. Codage et organisation

```
src/main/java/fr/hotline/i4/
  Client.java              entité JPA
  Ticket.java              entité JPA + getters @Transient
  Jpa.java                 EntityManagerFactory + surcharges
  SupportJpaController.java CRUD et transactions JPA
  SupportBean.java         bean JSF
  Launcher.java            Tomcat + WAR explosé

src/main/resources/
  META-INF/persistence.xml unité hotlinePU
  messages.properties / messages_en.properties

src/main/webapp/           vues XHTML + WEB-INF
src/test/java/…/JpaSmokeTest.java
```

## 6. Avantages et inconvénients

| Aspect | Avantages | Inconvénients |
|---|---|---|
| **JPA / Hibernate** | Plus de SQL manuel, mapping déclaratif, portabilité H2/MySQL, clés générées et transactions gérées. | Configuration lourde, cycle de vie des entités, `LazyInitializationException`, démarrage plus lent. |
| **Entités annotées** | Modèle objet unique réutilisé par les vues et la persistance. | Annotations nombreuses, risque de fuite du modèle vers la vue. |
| **JPQL + join fetch** | Requêtes typées, chargement des relations en une requête. | Moins familier que SQL, optimisation à surveiller. |
| **JSF conservé** | Continuité avec l'itération 3, validation et navigation déjà en place. | Dépendance à Mojarra/Weld et au serveur. |
| **WAR explosé** | Résout le conflit de classloaders Hibernate/entités. | Déploiement moins immédiat qu'un simple `java -cp`. |

**Bilan.** JPA simplifie nettement le code de persistance et rend le modèle
plus propre. Le coût est une configuration plus technique (unité de
persistance, classloaders, transactions). Spring Boot (itération 5) supprime
la plus grande partie de cette configuration grâce à l'auto-configuration.

## 7. Tests réalisés

| Test | Résultat attendu | Résultat |
|---|---|---|
| E-mail inconnu + demande | `register.xhtml`, brouillon conservé | OK |
| Inscription | ticket créé avec client associé | OK |
| E-mail connu | ticket créé sans inscription | OK |
| `list.xhtml` | tickets + clients affichés (join fetch) | OK |
| Validation JSF | messages sous les champs | OK |
| `JpaSmokeTest` | entités persistées, identifiants générés | OK |
| Base fichier H2 | données conservées entre deux démarrages | OK |

## 8. Annexe — code source

Le code complet est reproduit en annexe du PDF généré
(`RAPPORT.pdf`) et disponible dans le dossier `iteration-4-jsf-jpa/`.
