package com.sport.entrainement.training.domain.strategy;

import com.sport.entrainement.training.domain.model.ChargeEntrainement;
import com.sport.entrainement.training.domain.model.Duree;
import com.sport.entrainement.training.domain.model.Exercice;
import com.sport.entrainement.training.domain.model.Intensite;
import com.sport.entrainement.training.domain.model.TypeSeance;

import java.util.List;

public class HiitChargeStrategy implements CalculChargeStrategy {
    @Override
    public TypeSeance typeSupporte() {
        return TypeSeance.HIIT;
    }

    @Override
    public ChargeEntrainement calculerCharge(Duree duree, Intensite intensite, List<Exercice> exercices) {
        double score = duree.minutes() * intensite.niveau() * 1.45;
        return ChargeEntrainement.depuisScore(score);
    }
}
