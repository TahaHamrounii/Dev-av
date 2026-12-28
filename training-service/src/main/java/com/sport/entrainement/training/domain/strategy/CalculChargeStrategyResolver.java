package com.sport.entrainement.training.domain.strategy;

import com.sport.entrainement.training.domain.model.ChargeEntrainement;
import com.sport.entrainement.training.domain.model.Duree;
import com.sport.entrainement.training.domain.model.Exercice;
import com.sport.entrainement.training.domain.model.Intensite;
import com.sport.entrainement.training.domain.model.TypeSeance;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Selectionne dynamiquement la strategie de calcul de charge adaptee au TypeSeance.
 */
public class CalculChargeStrategyResolver {
    private final Map<TypeSeance, CalculChargeStrategy> strategies = new EnumMap<>(TypeSeance.class);
    private final CalculChargeStrategy defaultStrategy = new CalculChargeStrategy() {
        @Override
        public TypeSeance typeSupporte() {
            return TypeSeance.TECHNIQUE;
        }

        @Override
        public ChargeEntrainement calculerCharge(Duree duree, Intensite intensite, List<Exercice> exercices) {
            return ChargeEntrainement.depuisScore(duree.minutes() * intensite.niveau() * 0.85);
        }
    };

    public CalculChargeStrategyResolver() {
        register(new CardioChargeStrategy());
        register(new MusculationChargeStrategy());
        register(new HiitChargeStrategy());
        register(new RecuperationChargeStrategy());
        register(defaultStrategy);
    }

    private void register(CalculChargeStrategy strategy) {
        strategies.put(strategy.typeSupporte(), strategy);
    }

    public CalculChargeStrategy resolve(TypeSeance type) {
        return strategies.getOrDefault(type, defaultStrategy);
    }
}
