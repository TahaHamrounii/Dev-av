package com.sport.entrainement.fitness.domain.strategy;

import com.sport.entrainement.fitness.domain.model.EvaluationForme;
import com.sport.entrainement.fitness.domain.model.IndicateursPhysiologiques;
import com.sport.entrainement.fitness.domain.model.StatutAptitude;

/**
 * Implementation standard de la politique d'evaluation de mise en forme.
 */
public class StandardEvaluationFormeStrategy implements EvaluationFormeStrategy {

    @Override
    public EvaluationForme evaluer(IndicateursPhysiologiques indicateurs, double chargeCumulee) {
        // Base 100 penalisee par la fatigue, une FC repos elevee et une charge cumulee importante,
        // et bonifiee par une bonne qualite de sommeil.
        double penaliteFatigue = (indicateurs.niveauFatigue() - 1) * 6.0;
        double bonusSommeil = (indicateurs.qualiteSommeil() - 5) * 3.0;
        double penaliteFc = Math.max(0, indicateurs.frequenceCardiaqueRepos() - 65) * 0.5;
        double penaliteCharge = Math.min(35.0, chargeCumulee / 50.0);

        int score = (int) Math.round(100.0 - penaliteFatigue + bonusSommeil - penaliteFc - penaliteCharge);
        score = Math.max(0, Math.min(100, score));

        if (score < 40 || indicateurs.niveauFatigue() >= 9) {
            return new EvaluationForme(
                    score,
                    StatutAptitude.SURENTRAINEMENT,
                    "Risque eleve de surentrainement : repos obligatoire ou seance legere de recuperation active."
            );
        }
        if (score < 65 || indicateurs.niveauFatigue() >= 7) {
            return new EvaluationForme(
                    score,
                    StatutAptitude.REPOS_RECOMMANDE,
                    "Fatigue moderee detectee : priviligier une intensite reduite, hydratation et sommeil."
            );
        }
        return new EvaluationForme(
                score,
                StatutAptitude.APTE,
                "Bonne condition physique : l'athlete est apte a suivre son programme d'entrainement."
        );
    }
}
