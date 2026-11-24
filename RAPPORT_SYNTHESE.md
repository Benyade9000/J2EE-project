# Synthèse — Projet FAE 2026 : application Hotline

**Support technique Hotline — comparaison des cinq itérations**
Équipe : _(à compléter)_ — Date : 15 décembre 2026

---

## 1. Présentation du projet

Le projet consiste à développer, par itérations successives, une application
de **gestion de requêtes d'un support technique**. Chaque itération reprend
l'application précédente et remplace une brique technologique afin d'en
comparer les apports et les limites.

Deux cas d'utilisation sont traités dans toutes les versions :

1. **Inscription sur le site** : identification par adresse e-mail ; si
   l'adresse est inconnue, saisie du nom, du prénom et du téléphone.
2. **Stockage d'un problème technique** : enregistrement d'un ticket (sujet,
   description, date, statut) rattaché au client.

Fonctions complémentaires communes : liste des demandes, page de
confirmation, validation des saisies, échappement HTML, base H2 par défaut
avec bascule MySQL par configuration.

## 2. Vue d'ensemble des itérations

| Itération | Technologies | Rôle du contrôleur | Persistance | Port |
|---|---|---|---|---|
| 1 | JSP + JDBC | Les JSP elles-mêmes | SQL manuel dans des DAO | 8081 |
| 2 | Servlet + JSP + JDBC | `SupportServlet` unique | SQL manuel, transaction explicite | 8082 |
| 3 | JSF 4 + JDBC | `FacesServlet` + `SupportBean` | SQL manuel conservé | 8083 |
| 4 | JSF 4 + JPA | `FacesServlet` + `SupportBean` | Entités JPA / Hibernate | 8084 |
| 5 | Spring Boot + Thymeleaf + JPA | `SupportController` Spring MVC | Spring Data JPA | 8085 |

## 3. Architecture par itération

### 3.1 Itération 1 — JSP + JDBC (MVC 1)

Chaque page JSP lit les paramètres, appelle les DAO et construit le HTML.
C'est le modèle le plus direct, mais la présentation, la navigation et la
validation sont mélangées.

```
Navigateur → JSP → DAO JDBC → H2/MySQL
```

### 3.2 Itération 2 — Servlet + JSP + JDBC (MVC 2)

Une servlet unique (`/support`) joue le rôle de contrôleur : elle valide,
appelle `SupportService` et forward vers une JSP sous `WEB-INF/views`. Les
transactions JDBC sont explicites (commit / rollback).

```
Navigateur → SupportServlet → SupportService → DAO → H2/MySQL
                    ↓
             JSP /WEB-INF/views
```

### 3.3 Itération 3 — JSF + JDBC

Les JSP sont remplacées par des vues XHTML et un bean CDI. JSF gère la
liaison des champs, la validation, les messages et la navigation. La
persistance reste JDBC.

```
Navigateur → FacesServlet → SupportBean → SupportService → DAO → H2/MySQL
```

### 3.4 Itération 4 — JSF + JPA

Même couche web que l'itération 3, mais les tables deviennent des entités
JPA et les accès passent par `EntityManager` + transactions JPA.

```
Navigateur → FacesServlet → SupportBean → SupportJpaController → Entités → Hibernate → H2/MySQL
```

### 3.5 Itération 5 — Spring Boot

Spring Boot auto-configure Tomcat, Spring MVC, Thymeleaf, Spring Data JPA et
Hibernate. Le contrôleur est annoté, les formulaires sont validés par Bean
Validation et les repositories sont générés.

```
Navigateur → DispatcherServlet → SupportController → SupportService → Repositories → Hibernate → H2/MySQL
```

## 4. Schéma de navigation commun

Le parcours fonctionnel est identique dans les cinq itérations :

```
Demande (e-mail, sujet, description)
        │
        ▼
  client connu ?
   │          │
  non        oui
   │          │
   ▼          ▼
Inscription  Ticket créé
   │          │
   └────┬─────┘
        ▼
  Confirmation
        │
        ▼
  Liste des demandes
```

Les différences portent sur la **manière** de réaliser ce parcours :
pages JSP successives (it1), actions de servlet (it2), navigation JSF (it3 et
it4), URL Spring MVC (it5).

## 5. Comparaison des avantages et inconvénients

| Itération | Avantages | Inconvénients |
|---|---|---|
| **1. JSP + JDBC** | Simplicité extrême, peu de fichiers, flux HTTP immédiatement visible. | Mélange vue/logique, duplication, JSP rapidement illisibles, navigation dispersée. |
| **2. Servlet + JSP** | Séparation contrôleur/vue/persistance, validation centralisée, transaction unique, vues protégées. | Servlet unique qui grossit, code verbeux, SQL manuel, pas d'injection de dépendances. |
| **3. JSF + JDBC** | Vues déclaratives, validation et messages intégrés, état conservé, internationalisation. | Cycle de vie complexe, dépendance Mojarra/Weld, persistance toujours manuelle. |
| **4. JSF + JPA** | Plus de SQL manuel, mapping déclaratif, transactions JPA, portabilité H2/MySQL. | Configuration lourde, classloaders, `LazyInitializationException`, démarrage plus lent. |
| **5. Spring Boot** | Configuration minimale, transactions déclaratives, repositories générés, tests MockMvc, jar autonome. | Auto-configuration opaque, jar volumineux, verrouillage technologique. |

## 6. Ce que chaque itération apporte

- **Itération 1 → 2** : introduction du **contrôleur**. La navigation, la
  validation et les transactions quittent les JSP. C'est le gain
  architectural le plus visible.
- **Itération 2 → 3** : introduction d'un **framework de vue**. JSF supprime
  les scriptlets, gère l'état des formulaires et les messages d'erreur.
- **Itération 3 → 4** : introduction de **JPA**. Le SQL manuel et le mapping
  disparaissent au profit d'entités et de transactions gérées.
- **Itération 4 → 5** : introduction de **Spring Boot**. La configuration
  (serveur, datasource, transactions, validation) devient automatique ; le
  code applicatif est réduit au contrôleur, au service et aux repositories.

## 7. Choix techniques transverses

- **Java 17** et Jakarta EE 10 : compatibilité avec les Tomcat 10.1 et les
  versions de Mojarra/Hibernate utilisées en cours.
- **H2 en mode MySQL** par défaut : démonstration sans installation, SQL
  compatible avec MySQL.
- **MySQL** supporté par variables d'environnement (`HOTLINE_DB_URL`,
  `HOTLINE_DB_USER`, `HOTLINE_DB_PASSWORD`) sans modification du code.
- **Tomcat embarqué** pour les itérations 1 à 4, **Tomcat fourni par Spring
  Boot** pour l'itération 5 : lancement en une commande, versions maîtrisées.
- **Validation** : manuelle (it1–it3), JSF (it3–it4), Bean Validation (it5).
- **Sécurité de base** : requêtes préparées contre l'injection SQL,
  échappement HTML contre le XSS.

## 8. Tests et validation

Chaque itération a été testée de bout en bout :

| Itération | Parcours testé | Résultat |
|---|---|---|
| 1 | e-mail inconnu → inscription → ticket ; e-mail connu → ticket ; liste | OK |
| 2 | idem + transaction et client inconnu refusé (JUnit) | OK |
| 3 | idem + validation JSF et liste `h:dataTable` | OK |
| 4 | idem + persistance JPA et liste avec jointure | OK |
| 5 | idem + MockMvc (parcours complet et erreurs) | OK |

Les tests automatisés se lancent avec `mvnw.cmd test` dans chaque dossier.

## 9. Conclusion

Les cinq itérations remplissent le même contrat fonctionnel avec des
architectures de plus en plus découplées. Le passage du modèle 1 au modèle 2
apporte la séparation contrôleur/vue ; JSF simplifie les formulaires ; JPA
supprime le SQL manuel ; Spring Boot réduit la configuration au strict
minimum. Le choix final dépend du contexte : JSP/JDBC pour apprendre le
fondement HTTP et SQL, JSF pour une application Java EE classique, Spring
Boot pour un développement rapide et testable.

Le code complet de chaque itération figure en annexe de son rapport PDF
(`iteration-*/RAPPORT.pdf`).
