package com.sport.entrainement.training.domain.strategy;

import com.sport.entrainement.training.domain.model.ChargeEntrainement;
import com.sport.entrainement.training.domain.model.Duree;
import com.sport.entrainement.training.domain.model.Exercice;
import com.sport.entrainement.training.domain.model.Intensite;
import com.sport.entrainement.training.domain.model.TypeSeance;

import java.util.List;

public class MusculationChargeStrategy implements CalculChargeStrategy {
    @Override
    public TypeSeance typeSupporte() {
        return TypeSeance.MUSCULATION;
    }

    @Override
    public ChargeEntrainement calculerCharge(Duree duree, Intensite intensite, List<Exercice> exercices) {
        double tonnageBonus = exercices.stream()
                .mapToDouble(ex -> ex.getSeries() * ex.getRepetitions() * Math.max(ex.getPoidsKg(), 1.0))
                .sum() * 0.02;
        double score = (duree.minutes() * intensite.niveau() * 1.0) + tonnageBonus;
        return ChargeEntrainement.depuisScore(score);
    }
}
