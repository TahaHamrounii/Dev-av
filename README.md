# 🏋️ Entraînement et Mise en Forme — Microservices DDD (Spring Boot)

[![CI - Build & Tests](https://github.com/TahaHamrounii/Dev-av/actions/workflows/ci.yml/badge.svg)](https://github.com/TahaHamrounii/Dev-av/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Cloud Gateway](https://img.shields.io/badge/Spring_Cloud-Gateway-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.13-FF6600?style=for-the-badge&logo=rabbitmq&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![OpenAPI](https://img.shields.io/badge/OpenAPI-3.0.3-6BA539?style=for-the-badge&logo=openapiinitiative&logoColor=white)

> **Projet Développement Avancé** — Conception et réalisation d'une application microservices basée sur le **Domain-Driven Design (DDD)**, les **modèles de communication inter-services** (synchrone REST & asynchrone RabbitMQ) et les **Design Patterns**, dans le cadre du domaine **Sport (Collecte et suivi de données sportives)**.

- **Auteurs** : Taha Hamrouni & Mohamed Amine Jandoubi (`2ᵉ année Ingénieur Génie Logiciel G03`)
- **Domaine** : Sport
- **Sous-domaine** : Entraînement et Mise en Forme
- **Bounded Contexts** :
  1. **Entraînement (`training-service`, port `8081`)** — Programmes, séances, exercices et calcul de charge d'entraînement.
  2. **Mise en Forme (`fitness-service`, port `8082`)** — Profil physique, IMC, bilans physiologiques, évaluation d'aptitude et récupération.
  3. **API Gateway (`api-gateway`, port `8080`)** — Point d'entrée unique vers l'ensemble des microservices.

---

## 📑 Sommaire

1. [Conception Domain-Driven Design (DDD)](#1-conception-domain-driven-design-ddd)
2. [Architecture Microservices & Communication Inter-Services](#2-architecture-microservices--communication-inter-services)
3. [Design Patterns Utilisés](#3-design-patterns-utilisés)
4. [Structure du Projet](#4-structure-du-projet)
5. [Endpoints API REST](#5-endpoints-api-rest)
6. [Lancement avec Docker](#6-lancement-avec-docker)
7. [Tests & Documentation OpenAPI / Postman](#7-tests--documentation-openapi--postman)

---

## 1. Conception Domain-Driven Design (DDD)

### Langage Ubiquitaire (Ubiquitous Language)

| Terme métier | Bounded Context | Définition |
| :--- | :--- | :--- |
| **ProgrammeEntrainement** | Entraînement | Plan structuré pour un athlète sur une `PeriodeProgramme` avec un `ObjectifEntrainement` (`ENDURANCE`, `FORCE`, `PERTE_POIDS`, `PREPARATION_COMPETITION`, `REMISE_EN_FORME`). |
| **SeanceEntrainement** | Entraînement | Unité d'entraînement suivant le cycle `PLANIFIEE → EN_COURS → TERMINEE` (ou `ANNULEE`), composée d'`Exercice`s. |
| **ChargeEntrainement** | Entraînement | Score numérique et catégorie (`FAIBLE`, `MODEREE`, `ELEVEE`, `TRES_ELEVEE`) calculés à la fin d'une séance selon sa durée, son intensité RPE et son type. |
| **AptitudeAthlete** | Entraînement (ACL) | Vue locale de l'état de forme de l'athlète permettant d'autoriser ou refuser une séance intense. |
| **ProfilForme** | Mise en Forme | Agrégat regroupant la `Morphologie` (poids, taille, IMC), les `IndicateursPhysiologiques` (FC repos, sommeil, fatigue), la `chargeCumulee` et l'`EvaluationForme`. |
| **BilanForme** | Mise en Forme | Mesure périodique historisée dans le profil de l'athlète. |
| **StatutAptitude** | Mise en Forme | État d'aptitude : `APTE`, `REPOS_RECOMMANDE`, `SURENTRAINEMENT`. |
| **RecommandationRecuperation** | Mise en Forme | Alerte générée automatiquement lorsque la fatigue ou la charge cumulée atteint un seuil critique. |

### Éléments tactiques DDD

- **Agrégats** : `ProgrammeEntrainement`, `SeanceEntrainement`, `ProfilForme` (protègent leurs invariants métier).
- **Entités enfants** : `Exercice`, `BilanForme`, `RecommandationRecuperation`.
- **Value Objects immuables (`record`)** : `Duree`, `Intensite`, `ChargeEntrainement`, `PeriodeProgramme`, `AptitudeAthlete`, `Morphologie`, `IndicateursPhysiologiques`, `EvaluationForme`.
- **Domain Events** : `SeanceTermineeEvent`.
- **Repositories** : Interfaces définies dans `domain/port/out/`, implémentées dans `infrastructure/persistence/adapter/`.

---

## 2. Architecture Microservices & Communication Inter-Services

```mermaid
flowchart LR
    Client["Client / Postman"] --> GW["API Gateway :8080"]
    GW -->|/api/training/**| TS["training-service :8081"]
    GW -->|/api/fitness/**| FS["fitness-service :8082"]

    TS --> DB1[("PostgreSQL\ntraining_db")]
    FS --> DB2[("PostgreSQL\nfitness_db")]

    TS -- "1. Synchrone HTTP REST\nGET /api/fitness/profils/{id}/aptitude" --> FS
    TS -- "2. Asynchrone Event-Driven\nSeanceTermineeEvent" --> MQ[["RabbitMQ\nentrainement.events"]]
    MQ --> FS
```

### Modèles de communication implémentés

1. **Communication Synchrone (HTTP REST + Anti-Corruption Layer + Fallback)** :
   - Lors de la planification d'une séance (`POST /api/training/seances`), `training-service` interroge `fitness-service` (`GET /api/fitness/profils/{athleteId}/aptitude`).
   - Si l'athlète est en `SURENTRAINEMENT` et que la séance est intense (`RPE >= 7`, hors `RECUPERATION`), la planification est bloquée (`409 Conflict`).
   - Si `fitness-service` est indisponible, un **Fallback** renvoie une aptitude par défaut (`fallback: true`).
2. **Communication Asynchrone (Event-Driven / RabbitMQ)** :
   - Lorsqu'une séance est terminée (`POST /api/training/seances/{id}/terminer`), `training-service` publie un événement `SeanceTermineeEvent` sur l'exchange `entrainement.events` (routing key `seance.terminee`).
   - `fitness-service` consomme cet événement sur la queue `fitness.seance.terminee.queue`, incrémente la charge cumulée, ajuste la fatigue et génère automatiquement une recommandation de récupération si nécessaire.

---

## 3. Design Patterns Utilisés

| Pattern | Implémentation | Rôle |
| :--- | :--- | :--- |
| **Architecture Hexagonale (Ports & Adapters)** | `domain/`, `application/`, `infrastructure/`, `interfaces/` | Isoler totalement la logique métier de Spring, JPA, HTTP et RabbitMQ. |
| **Strategy** | `CalculChargeStrategy` (`Cardio`, `Musculation`, `HIIT`, `Recuperation`), `EvaluationFormeStrategy` | Adapter dynamiquement le calcul de charge et l'évaluation de forme sans modifier les agrégats. |
| **Factory** | `SeanceFactory` | Centraliser la création de `SeanceEntrainement` et vérifier la règle de non-surentraînement. |
| **Repository** | `ProgrammeRepository`, `SeanceRepository`, `ProfilFormeRepository` | Abstraire la persistance JPA derrière des ports du domaine. |
| **Anti-Corruption Layer & Fallback** | `FitnessAptitudeClientAdapter` | Traduire la réponse externe de `fitness-service` en Value Object `AptitudeAthlete` avec résilience. |
| **Database per Service** | `training_db` & `fitness_db` | Autonomie complète des données de chaque microservice. |
| **API Gateway** | `api-gateway` (Spring Cloud Gateway) | Point d'entrée unique et routage centralisé. |

---

## 4. Structure du Projet

```text
.
├── api-gateway/                  # Spring Cloud Gateway (port 8080)
├── training-service/             # Bounded Context Entrainement (port 8081)
│   └── src/main/java/.../training/
│       ├── domain/               # Modeles, Value Objects, Events, Strategy, Factory, Ports
│       ├── application/          # Services applicatifs (cas d'utilisation)
│       ├── infrastructure/       # Adaptateurs JPA, RestClient ACL, RabbitMQ Publisher
│       └── interfaces/rest/      # Controleurs REST & DTOs
├── fitness-service/              # Bounded Context Mise en Forme (port 8082)
│   └── src/main/java/.../fitness/
│       ├── domain/               # ProfilForme, Morphologie, Strategy d'evaluation, Ports
│       ├── application/          # Services applicatifs
│       ├── infrastructure/       # Adaptateurs JPA, RabbitMQ Listener
│       └── interfaces/rest/      # Controleurs REST & DTOs
├── docker/postgres/              # Script init-databases.sql (training_db & fitness_db)
├── docs/
│   ├── openapi.yaml              # Specification OpenAPI 3.0.3 (import direct Postman)
│   └── postman_collection.json   # Collection Postman (scenario complet en 10 etapes)
├── docker-compose.yml            # Orchestration complete (Postgres, RabbitMQ, 3 services)
└── pom.xml                       # POM parent Maven multi-modules
```

---

## 5. Endpoints API REST

Tous les appels passent par l'API Gateway (`http://localhost:8080`) :

| Service | Méthode | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **Fitness** | `POST` | `/api/fitness/profils` | Créer un profil de mise en forme |
| **Fitness** | `GET` | `/api/fitness/profils` | Lister tous les profils |
| **Fitness** | `GET` | `/api/fitness/profils/{athleteId}` | Consulter un profil complet (IMC, bilans, alertes) |
| **Fitness** | `GET` | `/api/fitness/profils/{athleteId}/aptitude` | Vérifier l'aptitude (`APTE`, `REPOS_RECOMMANDE`, `SURENTRAINEMENT`) |
| **Fitness** | `POST` | `/api/fitness/profils/{athleteId}/bilans` | Enregistrer un nouveau bilan physiologique |
| **Fitness** | `POST` | `/api/fitness/profils/{athleteId}/recuperation` | Enregistrer des jours de récupération |
| **Training** | `POST` | `/api/training/programmes` | Créer un programme d'entraînement |
| **Training** | `GET` | `/api/training/programmes` | Lister les programmes (filtre `?athleteId=`) |
| **Training** | `POST` | `/api/training/programmes/{id}/terminer` | Clôturer un programme |
| **Training** | `POST` | `/api/training/seances` | Planifier une séance (vérification synchrone d'aptitude) |
| **Training** | `GET` | `/api/training/seances` | Lister les séances (`?athleteId=`, `?programmeId=`) |
| **Training** | `POST` | `/api/training/seances/{id}/exercices` | Ajouter un exercice à une séance |
| **Training** | `POST` | `/api/training/seances/{id}/demarrer` | Démarrer une séance (`PLANIFIEE → EN_COURS`) |
| **Training** | `POST` | `/api/training/seances/{id}/terminer` | Terminer, calculer la charge & publier `SeanceTermineeEvent` |
| **Training** | `POST` | `/api/training/seances/{id}/annuler` | Annuler une séance |

---

## 6. Lancement avec Docker

```bash
docker compose up --build
```

Services disponibles :
- **API Gateway** : `http://localhost:8080`
- **Training Service** : `http://localhost:8081` — Swagger UI : `http://localhost:8081/swagger-ui.html`
- **Fitness Service** : `http://localhost:8082` — Swagger UI : `http://localhost:8082/swagger-ui.html`
- **RabbitMQ Management** : `http://localhost:15672` (`sport_user` / `sport_password`)
- **PostgreSQL** : `localhost:5432` (`training_db` & `fitness_db`)

---

## 7. Tests & Documentation OpenAPI / Postman

### Exécuter les tests unitaires et d'intégration (sans Docker, base H2 en mémoire)

```bash
mvn test
```

### Importer dans Postman

1. **Via OpenAPI** : Ouvrez Postman → **Import** → sélectionnez [`docs/openapi.yaml`](docs/openapi.yaml).
2. **Via Collection prête à l'emploi** : Importez [`docs/postman_collection.json`](docs/postman_collection.json) et exécutez les requêtes `1` à `10` dans l'ordre pour tester tout le cycle (profil → programme → séance → événement RabbitMQ → blocage surentraînement → récupération).
