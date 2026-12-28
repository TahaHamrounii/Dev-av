package com.sport.entrainement.fitness.interfaces.rest.dto;

import com.sport.entrainement.fitness.domain.model.ProfilForme;
import com.sport.entrainement.fitness.domain.model.StatutAptitude;

public record AptitudeResponse(
        String athleteId,
        StatutAptitude statutAptitude,
        int scoreForme,
        String recommandation
) {
    public static AptitudeResponse fromDomain(ProfilForme p) {
        return new AptitudeResponse(
                p.getAthleteId(),
                p.getEvaluationActuelle().statutAptitude(),
                p.getEvaluationActuelle().scoreForme(),
                p.getEvaluationActuelle().recommandation()
        );
    }
}
