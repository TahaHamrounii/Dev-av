package com.sport.entrainement.training.infrastructure.persistence.entity;

import com.sport.entrainement.training.domain.model.ObjectifEntrainement;
import com.sport.entrainement.training.domain.model.StatutProgramme;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "programmes_entrainement")
public class ProgrammeJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String athleteId;

    @Column(nullable = false)
    private String titre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ObjectifEntrainement objectif;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutProgramme statut;

    public ProgrammeJpaEntity() {
    }

    public ProgrammeJpaEntity(UUID id, String athleteId, String titre, ObjectifEntrainement objectif,
                              LocalDate dateDebut, LocalDate dateFin, StatutProgramme statut) {
        this.id = id;
        this.athleteId = athleteId;
        this.titre = titre;
        this.objectif = objectif;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statut = statut;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getAthleteId() { return athleteId; }
    public void setAthleteId(String athleteId) { this.athleteId = athleteId; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public ObjectifEntrainement getObjectif() { return objectif; }
    public void setObjectif(ObjectifEntrainement objectif) { this.objectif = objectif; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public StatutProgramme getStatut() { return statut; }
    public void setStatut(StatutProgramme statut) { this.statut = statut; }
}
