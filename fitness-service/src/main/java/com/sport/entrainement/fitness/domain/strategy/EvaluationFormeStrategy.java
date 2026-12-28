package com.sport.entrainement.fitness.domain.strategy;

import com.sport.entrainement.fitness.domain.model.EvaluationForme;
import com.sport.entrainement.fitness.domain.model.IndicateursPhysiologiques;

/**
 * Pattern Strategy / Policy : evalue le score de forme et le statut d'aptitude de l'athlete.
 */
public interface EvaluationFormeStrategy {
    EvaluationForme evaluer(IndicateursPhysiologiques indicateurs, double chargeCumulee);
}
