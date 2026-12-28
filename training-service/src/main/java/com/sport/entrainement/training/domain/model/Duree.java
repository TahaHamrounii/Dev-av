package com.sport.entrainement.training.domain.model;

/**
 * Value Object immuable representant la duree d'une seance d'entrainement en minutes.
 */
public record Duree(int minutes) {
    public Duree {
        if (minutes <= 0 || minutes > 480) {
            throw new IllegalArgumentException("La duree doit etre comprise entre 1 et 480 minutes");
        }
    }
}
