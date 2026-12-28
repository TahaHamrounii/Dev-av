# 🏋️ Entraînement et Mise en Forme — Microservices DDD (Spring Boot)

[![CI - Build & Tests](https://github.com/TahaHamrounii/Dev-av/actions/workflows/ci.yml/badge.svg)](https://github.com/TahaHamrounii/Dev-av/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![H2](https://img.shields.io/badge/H2-Database-1D4ED8?style=for-the-badge)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![OpenAPI](https://img.shields.io/badge/OpenAPI-3.0.3-6BA539?style=for-the-badge&logo=openapiinitiative&logoColor=white)

> **Projet Développement Avancé** — Application simple et claire en **2 microservices Spring Boot** appliquant le **Domain-Driven Design (DDD)**, la **communication inter-services**, les **Design Patterns** et **Docker**.

- **Auteurs** : Taha Hamrouni & Mohamed Amine Jandoubi (`2ᵉ année Ingénieur Génie Logiciel G03`)
- **Domaine** : Sport (Collecte de données sportives)
- **Sous-domaine** : Entraînement et Mise en Forme
- **Bounded Contexts** :
  1. **Entraînement (`training-service`, port `8081`)** — Planification et suivi des séances (`Seance`), calcul de charge.
  2. **Mise en Forme (`fitness-service`, port `8082`)** — Profil physique (`ProfilForme`), IMC, fatigue et statut d'aptitude.

---

## 1. Conception DDD & Langage Ubiquitaire

| Terme métier | Bounded Context | Rôle |
| :--- | :--- | :--- |
| **Seance** | Entraînement | Agrégat avec `athleteId`, `type` (`CARDIO`, `MUSCULATION`, `RECUPERATION`), `dureeMinutes`, `intensite` (1..10), `statut` (`PLANIFIEE`, `TERMINEE`) et `charge`. |
| **SeanceTermineeEvent** | Entraînement | Événement de domaine émis lorsqu'une séance passe à `TERMINEE`. |
| **ProfilForme** | Mise en Forme | Agrégat avec `athleteId`, `nom`, `poidsKg`, `tailleCm` (`imc` calculé), `fatigue` (1..10) et `statut`. |
| **StatutForme** | Mise en Forme | `APTE` (fatigue < 7), `REPOS_RECOMMANDE` (7..8), `SURENTRAINEMENT` (9..10). |

---

## 2. Architecture & Communication Inter-Services

```mermaid
flowchart LR
    Client["Postman / Swagger"] --> TS["training-service :8081\n(H2 training_db)"]
    Client --> FS["fitness-service :8082\n(H2 fitness_db)"]
    TS -- "1. GET /api/profils/{id}\n(Verification surentrainement + Fallback)" --> FS
    TS -- "2. SeanceTermineeEvent -> POST /fatigue" --> FS
```

- **Avant planification (`POST /api/seances`)** : `training-service` appelle `fitness-service` (`GET /api/profils/{athleteId}`) pour vérifier si l'athlète est en `SURENTRAINEMENT`. Si oui, toute séance intense (`intensite >= 7`, hors `RECUPERATION`) est refusée (`409 Conflict`).
- **À la fin d'une séance (`POST /api/seances/{id}/terminer`)** : `training-service` calcule la charge, émet un `SeanceTermineeEvent` (Spring Events) qui notifie automatiquement `fitness-service` (`POST /api/profils/{athleteId}/fatigue`) pour ajuster la fatigue.

---

## 3. Design Patterns Utilisés

| Pattern | Classe | Utilité |
| :--- | :--- | :--- |
| **Strategy** | `CalculChargeStrategy` | Calcule la charge selon le type (`CARDIO` ×1.2, `MUSCULATION` ×1.0, `RECUPERATION` ×0.5). |
| **Factory** | `SeanceFactory` | Valide les règles métier (durée, intensité, blocage surentraînement) à la création. |
| **Observer (Domain Event)** | `SeanceTermineeEvent` + `@EventListener` | Découple la clôture d'une séance de la notification vers `fitness-service`. |
| **Repository** | `SeanceRepository`, `ProfilFormeRepository` | Accès aux données isolé par microservice (**Database per Service**). |
| **Fallback** | `FitnessClient` | Applique le statut `APTE` par défaut si `fitness-service` est indisponible. |

---

## 4. Endpoints API REST

| Service | Méthode | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **Fitness (`:8082`)** | `POST` | `/api/profils` | Créer un profil (`athleteId`, `nom`, `poidsKg`, `tailleCm`, `fatigue`) |
| **Fitness (`:8082`)** | `GET` | `/api/profils` | Lister tous les profils |
| **Fitness (`:8082`)** | `GET` | `/api/profils/{athleteId}` | Consulter un profil (IMC, fatigue, statut) |
| **Fitness (`:8082`)** | `POST` | `/api/profils/{athleteId}/fatigue` | Ajuster la fatigue (`{"delta": 2}`) |
| **Fitness (`:8082`)** | `POST` | `/api/profils/{athleteId}/repos` | Enregistrer du repos (`-3` fatigue) |
| **Training (`:8081`)** | `POST` | `/api/seances` | Planifier une séance (`athleteId`, `type`, `dureeMinutes`, `intensite`) |
| **Training (`:8081`)** | `GET` | `/api/seances` | Lister les séances (`?athleteId=` optionnel) |
| **Training (`:8081`)** | `POST` | `/api/seances/{id}/terminer` | Terminer la séance, calculer la charge & notifier `fitness-service` |

---

## 5. Lancement, Tests & Postman

### Docker
```bash
docker compose up --build
```

### Tests JUnit
```bash
mvn test
```

### Postman, Conception & Swagger UI
- **Dossier de Conception (UML & DDD)** : [`docs/CONCEPTION.md`](docs/CONCEPTION.md) · PDF : [`docs/Dossier_Conception_Entrainement_Mise_En_Forme.pdf`](docs/Dossier_Conception_Entrainement_Mise_En_Forme.pdf)
- **Fiche de Présentation PDF** : [`docs/Fiche_Presentation_Entrainement_Mise_En_Forme.pdf`](docs/Fiche_Presentation_Entrainement_Mise_En_Forme.pdf)
- **OpenAPI** : Importer [`docs/openapi.yaml`](docs/openapi.yaml) dans Postman.
- **Collection prête à l'emploi** : Importer [`docs/postman_collection.json`](docs/postman_collection.json) (7 requêtes dans l'ordre).
- **Swagger UI** : `http://localhost:8081/swagger-ui.html` et `http://localhost:8082/swagger-ui.html`.
