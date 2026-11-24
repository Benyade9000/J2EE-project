# Projet FAE 2026 — Application Hotline (support technique)

Ce dépôt contient les **cinq itérations** du projet Hotline demandées dans le
sujet *Projet FAE 2026* (Pierre Lefebvre). Chaque itération est un projet
**autonome**, dans son propre dossier, avec son code, son README de lancement,
ses tests et son rapport (`RAPPORT.md` + `RAPPORT.pdf`).

## Sujet

Application de gestion de requêtes d'un support technique. Deux cas
d'utilisation sont traités dans **toutes** les itérations :

1. **Inscription sur le site** : un visiteur saisit son e-mail ; s'il est
   inconnu, il complète nom, prénom et téléphone.
2. **Stockage d'un problème technique** : la demande (sujet + description)
   est enregistrée et rattachée au client.

Chaque itération fournit : le code, l'explication de l'architecture, les
avantages et inconvénients, et un schéma de navigation.

## Les itérations

| # | Dossier | Technologies | Port | Modèle |
|---|---|---|---|---|
| 1 | [`iteration-1-jsp-jdbc`](iteration-1-jsp-jdbc/) | JSP + JDBC | 8081 | MVC 1 |
| 2 | [`iteration-2-servlet-jsp-jdbc`](iteration-2-servlet-jsp-jdbc/) | Servlet + JSP + JDBC | 8082 | MVC 2 |
| 3 | [`iteration-3-jsf-jdbc`](iteration-3-jsf-jdbc/) | JSF 4 + JDBC | 8083 | MVC 2 |
| 4 | [`iteration-4-jsf-jpa`](iteration-4-jsf-jpa/) | JSF 4 + JPA (Hibernate) | 8084 | MVC 2 |
| 5 | [`iteration-5-spring-boot`](iteration-5-spring-boot/) | Spring Boot + Thymeleaf + JPA | 8085 | MVC 2 |

## Prérequis communs

- **JDK 17** (`java -version` → 17.x). Les projets ciblent Java 17.
- **Aucun serveur ni base à installer** :
  - Tomcat 10.1 est embarqué (itérations 1 à 4) ou fourni par Spring Boot (5) ;
  - H2 est utilisé par défaut, en mode MySQL, dans un fichier
    `./data/hotline.mv.db` créé automatiquement.
- Maven est fourni par le **wrapper** (`mvnw.cmd` sous Windows, `./mvnw`
  sous Linux/macOS) : aucun Maven global n'est nécessaire.

## Lancement rapide

Ouvrir un terminal **dans le dossier de l'itération** :

```bat
cd iteration-1-jsp-jdbc
run.cmd
```

Puis ouvrir l'URL indiquée dans le README de l'itération. Les cinq
applications peuvent tourner en même temps (ports différents).

Sous Linux/macOS :

```bash
cd iteration-3-jsf-jdbc
./mvnw -DskipTests compile exec:java
```

> L'itération 4 construit un **WAR explosé** avant de démarrer
> (`run.cmd` s'en charge) : c'est nécessaire pour qu'Hibernate et les entités
> partagent le même classloader.

## Scénario de test commun

1. Ouvrir le formulaire de demande.
2. Saisir un e-mail **inconnu**, un sujet et une description.
3. Le formulaire d'inscription s'affiche (le brouillon est conservé).
4. Saisir prénom, nom, téléphone → la confirmation affiche le ticket.
5. Revenir au formulaire et refaire une demande avec le **même e-mail** :
   le ticket est créé directement, sans inscription.
6. Ouvrir la liste des demandes : les deux tickets apparaissent.
7. Tester les erreurs : e-mail invalide, champ vide, nom non alphabétique,
   téléphone non numérique.

## Base de données MySQL (optionnelle)

Chaque projet lit les variables d'environnement suivantes :

| Variable | Valeur par défaut |
|---|---|
| `HOTLINE_DB_URL` | `jdbc:h2:file:./data/hotline;MODE=MySQL;...` |
| `HOTLINE_DB_USER` | `sa` (H2) / `root` conseillé pour MySQL |
| `HOTLINE_DB_PASSWORD` | vide |

Exemple Windows :

```bat
set HOTLINE_DB_URL=jdbc:mysql://localhost:3306/hotline?useSSL=false&serverTimezone=UTC
set HOTLINE_DB_USER=root
set HOTLINE_DB_PASSWORD=secret
run.cmd
```

Le schéma est créé automatiquement (script SQL pour les itérations 1–3,
`hbm2ddl.auto=update` pour les itérations 4–5).

## Tests automatisés

Dans chaque dossier :

```bat
mvnw.cmd test
```

- It1 : `HotlineDaoTest` (DAO JDBC).
- It2 : `SupportServiceTest` (transaction, client inconnu).
- It3 : tests de la couche métier.
- It4 : `JpaSmokeTest` (persistance JPA sur H2 mémoire).
- It5 : `SupportFlowTest` (MockMvc, parcours complet + validation).

## Rapports

Chaque dossier contient :

- `README.md` : lancement, scénarios de test, architecture, dépannage ;
- `RAPPORT.md` : rapport détaillé (architecture, navigation, avantages /
  inconvénients, tests) ;
- `RAPPORT.pdf` : version PDF destinée au dépôt, avec le **code en annexe**.

Une synthèse comparant les cinq itérations est disponible à la racine :
[`RAPPORT_SYNTHESE.md`](RAPPORT_SYNTHESE.md) et
[`RAPPORT_SYNTHESE.pdf`](RAPPORT_SYNTHESE.pdf).

## Organisation

```
J2EE/
├─ README.md                     ce fichier
├─ RAPPORT_SYNTHESE.md/.pdf      synthèse comparative
├─ tools/build_reports.py        génération des PDF
├─ iteration-1-jsp-jdbc/
├─ iteration-2-servlet-jsp-jdbc/
├─ iteration-3-jsf-jdbc/
├─ iteration-4-jsf-jpa/
└─ iteration-5-spring-boot/
```

Chaque dossier d'itération contient `pom.xml`, `mvnw`/`mvnw.cmd`, `run.cmd`,
`README.md`, `RAPPORT.md`, `RAPPORT.pdf` et `src/`.

### Régénérer les PDF

Après modification d'un `RAPPORT.md` :

```bat
pip install markdown xhtml2pdf
python tools/build_reports.py
```

Le script convertit chaque `RAPPORT.md` en `RAPPORT.pdf` (page de garde,
sections, schémas ASCII, puis **annexe du code source**), ainsi que
`RAPPORT_SYNTHESE.md` en `RAPPORT_SYNTHESE.pdf`.

## Remarques

- Les fichiers `target/`, `data/` et les fichiers IDE sont ignorés
  (`.gitignore`).
- H2 est utilisé pour la démonstration ; MySQL est documenté et supporté pour
  le rendu sur la machine du professeur.
- Le dossier `apache-tomee-microprofile-11.0.0-M1/` présent à la racine est un
  serveur téléchargé hors projet : il n'est **pas** utilisé par les
  itérations.
