# Dossier de Conception — Entraînement et Mise en Forme

- **Étudiants** : Hamrouni Taha & Jandoubi Mohamed Amine (`2ᵉ année Ingénieur Génie Logiciel G03`)
- **Domaine** : Sport — Collecte de données sportives
- **Sous-domaine** : Entraînement et Mise en Forme
- **Version PDF imprimable** : [`Dossier_Conception_Entrainement_Mise_En_Forme.pdf`](Dossier_Conception_Entrainement_Mise_En_Forme.pdf)

---

## 1. Décomposition DDD & Context Map

```mermaid
flowchart TB
    Domaine["Domaine : SPORT"] --> SD["Sous-domaine : Entraînement et Mise en Forme"]
    SD --> BC1["Bounded Context : Entraînement\n(training-service :8081)"]
    SD --> BC2["Bounded Context : Mise en Forme\n(fitness-service :8082)"]
    BC1 -- "Customer / Supplier (REST)\nGET /api/profils/{id}\nPOST /api/profils/{id}/fatigue" --> BC2
```

---

## 2. Diagramme de Cas d'Utilisation

```mermaid
flowchart LR
    Coach(["Coach"])
    Athlete(["Athlète"])

    subgraph TS["Bounded Context : Entraînement (training-service)"]
        UC1(("Planifier une séance"))
        UC2(("Vérifier aptitude athlète"))
        UC3(("Lister les séances"))
        UC4(("Terminer une séance"))
        UC5(("Calculer la charge"))
    end

    subgraph FS["Bounded Context : Mise en Forme (fitness-service)"]
        UC6(("Créer un profil de forme"))
        UC7(("Consulter profil & IMC"))
        UC8(("Ajuster la fatigue"))
        UC9(("Enregistrer du repos"))
    end

    Coach --> UC1
    Coach --> UC3
    Coach --> UC6
    Coach --> UC7

    Athlete --> UC3
    Athlete --> UC4
    Athlete --> UC7
    Athlete --> UC9

    UC1 -. "<<include>>" .-> UC2
    UC4 -. "<<include>>" .-> UC5
    UC4 -. "<<include>>" .-> UC8
```

---

## 3. Diagramme de Classes (DDD & Design Patterns)

```mermaid
classDiagram
    direction LR

    namespace TrainingService {
        class Seance {
            <<Aggregate Root>>
            -Long id
            -String athleteId
            -TypeSeance type
            -int dureeMinutes
            -int intensite
            -StatutSeance statut
            -double charge
            +terminer() SeanceTermineeEvent
        }

        class TypeSeance {
            <<Enumeration>>
            CARDIO
            MUSCULATION
            RECUPERATION
        }

        class StatutSeance {
            <<Enumeration>>
            PLANIFIEE
            TERMINEE
        }

        class CalculChargeStrategy {
            <<Interface / Strategy>>
            +calculer(duree, intensite) double
            +pour(TypeSeance)$ CalculChargeStrategy
        }

        class SeanceFactory {
            <<Factory>>
            +creer(athleteId, type, duree, intensite, statut)$ Seance
        }

        class SeanceTermineeEvent {
            <<Domain Event>>
            +Long seanceId
            +String athleteId
            +TypeSeance type
            +double charge
        }
    }

    namespace FitnessService {
        class ProfilForme {
            <<Aggregate Root>>
            -String athleteId
            -String nom
            -double poidsKg
            -double tailleCm
            -int fatigue
            -StatutForme statut
            +ajusterFatigue(delta) void
            +reposer() void
            +getImc() double
        }

        class StatutForme {
            <<Enumeration>>
            APTE
            REPOS_RECOMMANDE
            SURENTRAINEMENT
        }
    }

    Seance --> TypeSeance
    Seance --> StatutSeance
    Seance ..> CalculChargeStrategy : utilise
    Seance ..> SeanceTermineeEvent : émet
    SeanceFactory ..> Seance : crée
    ProfilForme --> StatutForme
```

---

## 4. Diagrammes de Séquence

### 4.1 Scénario 1 — Planifier une séance (vérification du surentraînement)

```mermaid
sequenceDiagram
    actor Coach
    participant C as SeanceController
    participant S as SeanceService
    participant FC as FitnessClient
    participant FS as fitness-service (:8082)
    participant F as SeanceFactory
    participant DB as SeanceRepository (H2)

    Coach->>C: POST /api/seances (athleteId, type, duree, intensite)
    C->>S: planifier(...)
    S->>FC: getStatutAthlete(athleteId)
    FC->>FS: GET /api/profils/{athleteId}
    alt fitness-service disponible
        FS-->>FC: 200 OK (statut = APTE | REPOS_RECOMMANDE | SURENTRAINEMENT)
    else indisponible (Fallback)
        FC-->>FC: statut = "APTE"
    end
    FC-->>S: statutAthlete
    S->>F: creer(athleteId, type, duree, intensite, statutAthlete)
    alt SURENTRAINEMENT et séance intense (intensite >= 7)
        F-->>C: IllegalStateException -> 409 Conflict
        C-->>Coach: 409 Conflict ("Athlete en SURENTRAINEMENT")
    else Autorisé
        F-->>S: Seance (PLANIFIEE)
        S->>DB: save(seance)
        DB-->>S: Seance sauvegardée
        S-->>C: Seance
        C-->>Coach: 201 Created
    end
```

### 4.2 Scénario 2 — Terminer une séance (Strategy + Domain Event + Mise à jour fatigue)

```mermaid
sequenceDiagram
    actor Athlete
    participant C as SeanceController
    participant S as SeanceService
    participant A as Seance (Aggregate)
    participant ST as CalculChargeStrategy
    participant DB as SeanceRepository
    participant EV as Spring Events
    participant FC as FitnessClient
    participant FS as fitness-service (:8082)

    Athlete->>C: POST /api/seances/{id}/terminer
    C->>S: terminer(id)
    S->>DB: findById(id)
    DB-->>S: seance
    S->>A: terminer()
    A->>ST: pour(type).calculer(duree, intensite)
    ST-->>A: charge
    A-->>S: SeanceTermineeEvent(id, athleteId, type, charge)
    S->>DB: save(seance [TERMINEE])
    S->>EV: publishEvent(SeanceTermineeEvent)
    EV->>S: @EventListener onSeanceTerminee(event)
    S->>FC: notifierSeanceTerminee(athleteId, type, charge)
    FC->>FS: POST /api/profils/{athleteId}/fatigue {delta}
    FS-->>FC: 200 OK (ProfilForme réévalué)
    S-->>C: Seance (TERMINEE, charge)
    C-->>Athlete: 200 OK
```
