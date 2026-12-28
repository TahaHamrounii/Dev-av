package com.sport.entrainement.training.domain.strategy;

import com.sport.entrainement.training.domain.model.ChargeEntrainement;
import com.sport.entrainement.training.domain.model.Duree;
import com.sport.entrainement.training.domain.model.Exercice;
import com.sport.entrainement.training.domain.model.Intensite;
import com.sport.entrainement.training.domain.model.TypeSeance;

import java.util.List;

public class RecuperationChargeStrategy implements CalculChargeStrategy {
    @Override
    public TypeSeance typeSupporte() {
        return TypeSeance.RECUPERATION;
    }

    @Override
    public ChargeEntrainement calculerCharge(Duree duree, Intensite intensite, List<Exercice> exercices) {
        double score = duree.minutes() * intensite.niveau() * 0.5;
        return ChargeEntrainement.depuisScore(score);
    }
}
