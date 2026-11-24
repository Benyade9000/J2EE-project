# Hotline — Itération 3 : JSF + JDBC

Troisième itération du projet FAE 2026. La couche web passe à **Jakarta Server
Faces (JSF 4 / Mojarra)** : plus de servlet ni de JSP écrites à la main, mais
des vues XHTML déclaratives et un bean managé CDI. La persistance reste
assurée par **JDBC**.

## Fonctionnalités

1. **Inscription d'un client** (e-mail inconnu → formulaire → compte créé).
2. **Stockage d'un problème technique** (ticket rattaché au client).

Plus : liste des demandes, confirmation, validation avec messages affichés
sous chaque champ, textes externalisés dans un fichier de ressources
(`messages.properties`, français + anglais).

## Prérequis

- **JDK 17**.
- Aucun serveur à installer : Tomcat 10.1 embarqué + Mojarra 4.0.5 + Weld.
- Maven fourni par le wrapper.

## Lancement

```bat
run.cmd
```

ou :

```bat
mvnw.cmd -DskipTests compile exec:java
```

Application : **http://localhost:8083/index.xhtml**

## Scénarios de test

### 1. Client inconnu

1. Ouvrir <http://localhost:8083/index.xhtml>.
2. Saisir `jsf@exemple.fr`, sujet `Serveur KO`, description libre, puis
   `Envoyer la demande`.
3. JSF affiche `register.xhtml` : l'e-mail et le brouillon sont conservés.
4. Saisir `Jules`, `Bernard`, `0712345678`.
5. `confirmation.xhtml` affiche `Ticket #…` et le détail.

### 2. Client connu

- Revenir à `index.xhtml`, saisir le même e-mail : le ticket est créé
  directement.

### 3. Liste

- Le lien `Demandes` affiche `list.xhtml` et le tableau des tickets
  (`h:dataTable`).

### 4. Validation

- Champs vides → messages `h:message` à côté des champs.
- Prénom/nom non alphabétiques → message d'erreur.
- Téléphone non numérique → message d'erreur.
- La saisie correcte est conservée en cas d'erreur.

### 5. Localisation

- Les libellés viennent de `messages.properties` (fr) et
  `messages_en.properties` (en). La locale par défaut est `fr`
  (`faces-config.xml`).

## Architecture (JSF + JDBC)

```
Navigateur
   │  requête JSF (POST/GET)
   ▼
FacesServlet (cycle de vie JSF)
   │  liaison des champs, validation, navigation
   ▼
SupportBean (@Named @SessionScoped)
   │  actions : envoyer(), inscrire(), chargerListe()
   ▼
SupportService ──► ClientDao / TicketDao ──► H2 / MySQL
```

- Les vues XHTML utilisent `h:form`, `h:inputText`, `h:message`,
  `h:dataTable` : pas de balise HTML générée à la main pour les formulaires.
- `SupportBean` conserve l'état du formulaire en session (portée session).
- La navigation est déclarative (`action="confirmation?faces-redirect=true"`).
- Le fichier `faces-config.xml` déclare le bundle de messages et les locales.

## Structure du projet

```
iteration-3-jsf-jdbc/
├─ pom.xml, run.cmd, mvnw.cmd
├─ src/main/java/fr/hotline/i3/
│  ├─ SupportBean.java          (bean managé CDI)
│  ├─ SupportService.java       (métier + transactions JDBC)
│  ├─ ClientDao.java, TicketDao.java, Db.java
│  ├─ Client.java, Ticket.java
│  └─ Launcher.java             (Tomcat 10.1 + Mojarra + Weld)
├─ src/main/resources/
│  ├─ messages.properties, messages_en.properties
│  └─ db/schema.sql
├─ src/main/webapp/
│  ├─ index.xhtml, register.xhtml
│  ├─ confirmation.xhtml, list.xhtml
│  ├─ static/style.css
│  └─ WEB-INF/ (web.xml, faces-config.xml, beans.xml)
└─ src/test/java/fr/hotline/i3/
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

Le schéma est créé par `Db.init()` à partir de `db/schema.sql`.

## Tests automatisés

```bat
mvnw.cmd test
```

Les tests unitaires de la couche métier vérifient les mêmes parcours que
l'itération 2 (inscription, ticket, client inconnu).

## Avantages / inconvénients

**Avantages** : vues déclaratives, validation et messages intégrés, cycle de
vie géré par le framework, moins de code HTML/Java mélangé, état du formulaire
conservé, internationalisation simple.

**Inconvénients** : courbe d'apprentissage JSF, cycle de vie complexe,
difficulté à déboguer les erreurs de conversion/validation, dépendance forte
au serveur et à Mojarra/Weld. La persistance reste du JDBC manuel : c'est ce
que corrige l'itération 4 avec JPA.
