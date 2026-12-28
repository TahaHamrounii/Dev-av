package com.sport.entrainement.training.domain.model;

import com.sport.entrainement.training.domain.event.SeanceTermineeEvent;
import com.sport.entrainement.training.domain.strategy.CalculChargeStrategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Aggregate Root representant une seance d'entrainement et son cycle de vie.
 */
public class SeanceEntrainement {
    private final UUID id;
    private final String athleteId;
    private final UUID programmeId;
    private final String titre;
    private final TypeSeance type;
    private final LocalDateTime datePlanifiee;
    private Duree duree;
    private Intensite intensite;
    private StatutSeance statut;
    private ChargeEntrainement chargeCalculee;
    private final List<Exercice> exercices;

    public SeanceEntrainement(
            UUID id,
            String athleteId,
            UUID programmeId,
            String titre,
            TypeSeance type,
            LocalDateTime datePlanifiee,
            Duree duree,
            Intensite intensite,
            StatutSeance statut,
            ChargeEntrainement chargeCalculee,
            List<Exercice> exercices
    ) {
        if (athleteId == null || athleteId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de l'athlete est obligatoire");
        }
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre de la seance est obligatoire");
        }
        if (type == null) {
            throw new IllegalArgumentException("Le type de seance est obligatoire");
        }
        if (datePlanifiee == null) {
            throw new IllegalArgumentException("La date planifiee est obligatoire");
        }
        if (duree == null) {
            throw new IllegalArgumentException("La duree est obligatoire");
        }
        if (intensite == null) {
            throw new IllegalArgumentException("L'intensite est obligatoire");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.athleteId = athleteId.trim();
        this.programmeId = programmeId;
        this.titre = titre.trim();
        this.type = type;
        this.datePlanifiee = datePlanifiee;
        this.duree = duree;
        this.intensite = intensite;
        this.statut = statut != null ? statut : StatutSeance.PLANIFIEE;
        this.chargeCalculee = chargeCalculee;
        this.exercices = new ArrayList<>(exercices != null ? exercices : List.of());
    }

    public void ajouterExercice(Exercice exercice) {
        if (this.statut == StatutSeance.TERMINEE || this.statut == StatutSeance.ANNULEE) {
            throw new IllegalStateException("Impossible d'ajouter un exercice a une seance terminee ou annulee");
        }
        this.exercices.add(exercice);
    }

    public void demarrer() {
        if (this.statut != StatutSeance.PLANIFIEE) {
            throw new IllegalStateException("Seule une seance PLANIFIEE peut etre demarree");
        }
        this.statut = StatutSeance.EN_COURS;
    }

    public SeanceTermineeEvent terminer(Duree dureeReelle, Intensite intensiteReelle, CalculChargeStrategy strategy) {
        if (this.statut != StatutSeance.PLANIFIEE && this.statut != StatutSeance.EN_COURS) {
            throw new IllegalStateException("Seule une seance PLANIFIEE ou EN_COURS peut etre terminee");
        }
        if (dureeReelle != null) {
            this.duree = dureeReelle;
        }
        if (intensiteReelle != null) {
            this.intensite = intensiteReelle;
        }
        this.chargeCalculee = strategy.calculerCharge(this.duree, this.intensite, this.exercices);
        this.statut = StatutSeance.TERMINEE;

        return new SeanceTermineeEvent(
                this.id,
                this.athleteId,
                this.type.name(),
                this.duree.minutes(),
                this.intensite.niveau(),
                this.chargeCalculee.score(),
                this.chargeCalculee.categorie(),
                LocalDateTime.now()
        );
    }

    public void annuler() {
        if (this.statut == StatutSeance.TERMINEE) {
            throw new IllegalStateException("Impossible d'annuler une seance deja terminee");
        }
        this.statut = StatutSeance.ANNULEE;
    }

    public UUID getId() {
        return id;
    }

    public String getAthleteId() {
        return athleteId;
    }

    public UUID getProgrammeId() {
        return programmeId;
    }

    public String getTitre() {
        return titre;
    }

    public TypeSeance getType() {
        return type;
    }

    public LocalDateTime getDatePlanifiee() {
        return datePlanifiee;
    }

    public Duree getDuree() {
        return duree;
    }

    public Intensite getIntensite() {
        return intensite;
    }

    public StatutSeance getStatut() {
        return statut;
    }

    public ChargeEntrainement getChargeCalculee() {
        return chargeCalculee;
    }

    public List<Exercice> getExercices() {
        return Collections.unmodifiableList(exercices);
    }
}
