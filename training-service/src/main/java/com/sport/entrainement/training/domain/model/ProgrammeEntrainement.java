package com.sport.entrainement.training.domain.model;

import java.util.UUID;

/**
 * Aggregate Root representant un programme d'entrainement personnalise pour un athlete.
 */
public class ProgrammeEntrainement {
    private final UUID id;
    private final String athleteId;
    private final String titre;
    private final ObjectifEntrainement objectif;
    private final PeriodeProgramme periode;
    private StatutProgramme statut;

    public ProgrammeEntrainement(
            UUID id,
            String athleteId,
            String titre,
            ObjectifEntrainement objectif,
            PeriodeProgramme periode,
            StatutProgramme statut
    ) {
        if (athleteId == null || athleteId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de l'athlete est obligatoire");
        }
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre du programme est obligatoire");
        }
        if (objectif == null) {
            throw new IllegalArgumentException("L'objectif d'entrainement est obligatoire");
        }
        if (periode == null) {
            throw new IllegalArgumentException("La periode du programme est obligatoire");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.athleteId = athleteId.trim();
        this.titre = titre.trim();
        this.objectif = objectif;
        this.periode = periode;
        this.statut = statut != null ? statut : StatutProgramme.ACTIF;
    }

    public void terminer() {
        if (this.statut != StatutProgramme.ACTIF) {
            throw new IllegalStateException("Seul un programme ACTIF peut etre termine");
        }
        this.statut = StatutProgramme.TERMINE;
    }

    public void archiver() {
        this.statut = StatutProgramme.ARCHIVE;
    }

    public UUID getId() {
        return id;
    }

    public String getAthleteId() {
        return athleteId;
    }

    public String getTitre() {
        return titre;
    }

    public ObjectifEntrainement getObjectif() {
        return objectif;
    }

    public PeriodeProgramme getPeriode() {
        return periode;
    }

    public StatutProgramme getStatut() {
        return statut;
    }
}
