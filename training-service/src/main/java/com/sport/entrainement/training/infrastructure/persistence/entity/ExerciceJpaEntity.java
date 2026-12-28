package com.sport.entrainement.training.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "exercices_seance")
public class ExerciceJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private int series;

    @Column(nullable = false)
    private int repetitions;

    @Column(nullable = false)
    private double poidsKg;

    public ExerciceJpaEntity() {
    }

    public ExerciceJpaEntity(UUID id, String nom, int series, int repetitions, double poidsKg) {
        this.id = id;
        this.nom = nom;
        this.series = series;
        this.repetitions = repetitions;
        this.poidsKg = poidsKg;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getSeries() { return series; }
    public void setSeries(int series) { this.series = series; }
    public int getRepetitions() { return repetitions; }
    public void setRepetitions(int repetitions) { this.repetitions = repetitions; }
    public double getPoidsKg() { return poidsKg; }
    public void setPoidsKg(double poidsKg) { this.poidsKg = poidsKg; }
}
