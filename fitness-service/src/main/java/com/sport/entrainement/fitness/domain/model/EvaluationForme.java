package com.sport.entrainement.fitness.domain.model;

/**
 * Value Object immuable resultant de l'evaluation de la forme physique d'un athlete.
 */
public record EvaluationForme(
        int scoreForme,
        StatutAptitude statutAptitude,
        String recommandation
) {
    public EvaluationForme {
        if (scoreForme < 0 || scoreForme > 100) {
            throw new IllegalArgumentException("Le score de forme doit etre compris entre 0 et 100");
        }
        if (statutAptitude == null) {
            throw new IllegalArgumentException("Le statut d'aptitude est obligatoire");
        }
    }
}
