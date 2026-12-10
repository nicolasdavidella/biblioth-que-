# Gestion de bibliothèque

Application web de gestion de bibliothèque : **Java 17, Maven, Spring Boot 3, Thymeleaf, Spring Data JPA, H2 en mémoire**.

## Lancer le projet

Prérequis : JDK 17 ou plus récent, Maven 3.6+.

```bash
mvn spring-boot:run
```

Puis ouvrir <http://localhost:8080>.

Autres commandes :

```bash
mvn test      # lance les tests
mvn package   # produit target/bibliotheque-1.0.0.jar
java -jar target/bibliotheque-1.0.0.jar
```

Avec un IDE (IntelliJ, Eclipse, VS Code) : importer le dossier comme projet Maven, puis exécuter `BibliothequeApplication`.

## Base de données H2

La base est **en mémoire** : elle est recréée à chaque démarrage, puis remplie avec quelques données
d'exemple par `DataLoader` (8 livres, 3 membres, 4 emprunts dont un en retard).
Pour repartir d'une base vide, supprimer le composant `DataLoader`.

Console H2 : <http://localhost:8080/h2-console>
- JDBC URL : `jdbc:h2:mem:bibliotheque`
- Utilisateur : `sa`, mot de passe : vide

## Fonctionnalités

- **Livres** : liste, recherche par titre ou auteur, ajout, modification, suppression.
- **Membres** : liste, inscription, modification, suppression.
- **Emprunts** : enregistrer un emprunt, enregistrer un retour, liste des emprunts en cours, historique.
- **Accueil** : chiffres clés et liste des retours en retard.

Règles de gestion :
- un ISBN et une adresse e-mail ne peuvent exister qu'une fois ;
- un livre déjà emprunté ne peut pas être emprunté à nouveau ;
- un membre ne peut pas avoir plus de 3 emprunts en cours (`EmpruntService.MAX_EMPRUNTS_PAR_MEMBRE`) ;
- la durée d'un prêt va de 1 à 60 jours (14 par défaut) ;
- un livre ou un membre qui a un historique d'emprunts ne peut pas être supprimé ;
- un emprunt est « en retard » quand sa date de retour prévue est dépassée et que le livre n'est pas rendu.

## Structure

```
src/main/java/com/exemple/bibliotheque
├── BibliothequeApplication.java
├── DataLoader.java              données d'exemple
├── model/                       Livre, Membre, Emprunt (entités JPA + validation)
├── repository/                  interfaces Spring Data JPA
├── service/                     règles de gestion (+ statistiques)
├── dto/EmpruntForm.java         formulaire d'emprunt
├── controller/                  contrôleurs MVC + gestion des erreurs
└── exception/                   BusinessException, RessourceIntrouvableException

src/main/resources
├── application.properties
├── messages.properties          messages d'erreur de saisie
├── static/css/style.css
└── templates/                   pages Thymeleaf (index, livres/, membres/, emprunts/, fragments/)

src/test/java/...                tests du contexte et du service d'emprunt
```

## Modèle de données

- `Livre` (id, titre, auteur, isbn, anneePublication, disponible)
- `Membre` (id, nom, email, dateInscription)
- `Emprunt` (id, livre → `@ManyToOne`, membre → `@ManyToOne`, dateEmprunt, dateRetourPrevue, dateRetourEffective)
