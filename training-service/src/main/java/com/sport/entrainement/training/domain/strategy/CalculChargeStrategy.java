package com.sport.entrainement.training.domain.strategy;

import com.sport.entrainement.training.domain.model.ChargeEntrainement;
import com.sport.entrainement.training.domain.model.Duree;
import com.sport.entrainement.training.domain.model.Exercice;
import com.sport.entrainement.training.domain.model.Intensite;
import com.sport.entrainement.training.domain.model.TypeSeance;

import java.util.List;

/**
 * Pattern Strategy : definit la politique de calcul de la charge d'entrainement selon le type de seance.
 */
public interface CalculChargeStrategy {
    TypeSeance typeSupporte();

    ChargeEntrainement calculerCharge(Duree duree, Intensite intensite, List<Exercice> exercices);
}
