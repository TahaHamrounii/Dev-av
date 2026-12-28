package com.sport.entrainement.training.domain.model;

/**
 * Value Object (Anti-Corruption Layer) traduisant l'aptitude recue depuis le Bounded Context Mise en Forme.
 */
public record AptitudeAthlete(
        String athleteId,
        String statut,
        int scoreForme,
        String recommandation,
        boolean fallback
) {
    public boolean estEnSurentrainement() {
        return "SURENTRAINEMENT".equalsIgnoreCase(statut);
    }
}
