package com.sport.entrainement.training.domain.model;

import java.util.UUID;

/**
 * Entite enfant appartenant a l'agregat SeanceEntrainement.
 */
public class Exercice {
    private final UUID id;
    private final String nom;
    private final int series;
    private final int repetitions;
    private final double poidsKg;

    public Exercice(UUID id, String nom, int series, int repetitions, double poidsKg) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'exercice est obligatoire");
        }
        if (series <= 0) {
            throw new IllegalArgumentException("Le nombre de series doit etre positif");
        }
        if (repetitions <= 0) {
            throw new IllegalArgumentException("Le nombre de repetitions doit etre positif");
        }
        if (poidsKg < 0) {
            throw new IllegalArgumentException("Le poids ne peut pas etre negatif");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.nom = nom.trim();
        this.series = series;
        this.repetitions = repetitions;
        this.poidsKg = poidsKg;
    }

    public UUID getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getSeries() {
        return series;
    }

    public int getRepetitions() {
        return repetitions;
    }

    public double getPoidsKg() {
        return poidsKg;
    }
}
