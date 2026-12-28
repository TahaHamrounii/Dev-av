package com.sport.entrainement.training.domain.model;

/**
 * Value Object immuable representant l'intensite percue (RPE de 1 a 10).
 */
public record Intensite(int niveau) {
    public Intensite {
        if (niveau < 1 || niveau > 10) {
            throw new IllegalArgumentException("L'intensite (RPE) doit etre comprise entre 1 et 10");
        }
    }

    public boolean estElevee() {
        return niveau >= 7;
    }
}
