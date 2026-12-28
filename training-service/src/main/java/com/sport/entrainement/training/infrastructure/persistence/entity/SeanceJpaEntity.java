package com.sport.entrainement.training.infrastructure.persistence.entity;

import com.sport.entrainement.training.domain.model.StatutSeance;
import com.sport.entrainement.training.domain.model.TypeSeance;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "seances_entrainement")
public class SeanceJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String athleteId;

    private UUID programmeId;

    @Column(nullable = false)
    private String titre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeSeance type;

    @Column(nullable = false)
    private LocalDateTime datePlanifiee;

    @Column(nullable = false)
    private int dureeMinutes;

    @Column(nullable = false)
    private int intensiteRpe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutSeance statut;

    private Double chargeScore;

    private String chargeCategorie;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "seance_id")
    private List<ExerciceJpaEntity> exercices = new ArrayList<>();

    public SeanceJpaEntity() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getAthleteId() { return athleteId; }
    public void setAthleteId(String athleteId) { this.athleteId = athleteId; }
    public UUID getProgrammeId() { return programmeId; }
    public void setProgrammeId(UUID programmeId) { this.programmeId = programmeId; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public TypeSeance getType() { return type; }
    public void setType(TypeSeance type) { this.type = type; }
    public LocalDateTime getDatePlanifiee() { return datePlanifiee; }
    public void setDatePlanifiee(LocalDateTime datePlanifiee) { this.datePlanifiee = datePlanifiee; }
    public int getDureeMinutes() { return dureeMinutes; }
    public void setDureeMinutes(int dureeMinutes) { this.dureeMinutes = dureeMinutes; }
    public int getIntensiteRpe() { return intensiteRpe; }
    public void setIntensiteRpe(int intensiteRpe) { this.intensiteRpe = intensiteRpe; }
    public StatutSeance getStatut() { return statut; }
    public void setStatut(StatutSeance statut) { this.statut = statut; }
    public Double getChargeScore() { return chargeScore; }
    public void setChargeScore(Double chargeScore) { this.chargeScore = chargeScore; }
    public String getChargeCategorie() { return chargeCategorie; }
    public void setChargeCategorie(String chargeCategorie) { this.chargeCategorie = chargeCategorie; }
    public List<ExerciceJpaEntity> getExercices() { return exercices; }
    public void setExercices(List<ExerciceJpaEntity> exercices) { this.exercices = exercices; }
}
