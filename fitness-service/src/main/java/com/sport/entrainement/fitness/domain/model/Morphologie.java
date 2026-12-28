package com.sport.entrainement.fitness.domain.model;

/**
 * Value Object immuable representant la morphologie de l'athlete et son IMC.
 */
public record Morphologie(double poidsKg, double tailleCm) {
    public Morphologie {
        if (poidsKg <= 20 || poidsKg > 300) {
            throw new IllegalArgumentException("Le poids doit etre compris entre 20 et 300 kg");
        }
        if (tailleCm < 100 || tailleCm > 250) {
            throw new IllegalArgumentException("La taille doit etre comprise entre 100 et 250 cm");
        }
    }

    public double imc() {
        double tailleMetres = tailleCm / 100.0;
        return Math.round((poidsKg / (tailleMetres * tailleMetres)) * 10.0) / 10.0;
    }

    public String categorieImc() {
        double val = imc();
        if (val < 18.5) return "INSUFFISANCE_PONDERALE";
        if (val < 25.0) return "NORMAL";
        if (val < 30.0) return "SURPOIDS";
        return "OBESITE";
    }
}
