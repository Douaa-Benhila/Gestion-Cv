# Gestion de CV

Application web de gestion de CV et d'annuaire de personnes.
Chaque personne a un profil et un CV (une liste d'activités : formation, expérience, projets…).

- **Consulter** l'annuaire, rechercher une personne et voir les CV : libre, sans connexion.
- **Modifier** son CV et son profil : après connexion, uniquement les siens.
- **Coopter** (créer) une nouvelle personne : réservé aux personnes connectées.

Technologies : Spring Boot (API REST, JWT) + VueJS/Bootstrap + base HSQLDB en mémoire
(remplie automatiquement avec 100 000 CV au démarrage).

## Prérequis

JDK 25 et Maven.

## Lancer avec le jar

```bash
mvn clean package
java -jar [target/myapp.jar]
```

## Lancer sans jar (depuis le terminal)

```bash
mvn spring-boot:run
```

## Ouvrir l'application

Attendre le message `100000 CV initialisés` dans le terminal, puis ouvrir :

**http://localhost:8081/frontend/index.html**

## Se connecter

| Adresse électronique | Mot de passe |
|---|---|
| user1@test.fr | Password1 |
