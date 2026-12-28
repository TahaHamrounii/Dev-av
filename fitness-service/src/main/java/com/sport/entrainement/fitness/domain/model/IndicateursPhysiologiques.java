package com.sport.entrainement.fitness.domain.model;

/**
 * Value Object immuable regroupant les indicateurs physiologiques cles de mise en forme.
 */
public record IndicateursPhysiologiques(
        int frequenceCardiaqueRepos,
        int qualiteSommeil,
        int niveauFatigue
) {
    public IndicateursPhysiologiques {
        if (frequenceCardiaqueRepos < 30 || frequenceCardiaqueRepos > 130) {
            throw new IllegalArgumentException("La frequence cardiaque au repos doit etre entre 30 et 130 bpm");
        }
        if (qualiteSommeil < 1 || qualiteSommeil > 10) {
            throw new IllegalArgumentException("La qualite du sommeil doit etre entre 1 et 10");
        }
        if (niveauFatigue < 1 || niveauFatigue > 10) {
            throw new IllegalArgumentException("Le niveau de fatigue doit etre entre 1 et 10");
        }
    }
}
