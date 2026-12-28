package com.sport.entrainement.fitness;

import com.sport.entrainement.fitness.domain.model.IndicateursPhysiologiques;
import com.sport.entrainement.fitness.domain.model.Morphologie;
import com.sport.entrainement.fitness.domain.model.ProfilForme;
import com.sport.entrainement.fitness.domain.model.StatutAptitude;
import com.sport.entrainement.fitness.domain.strategy.StandardEvaluationFormeStrategy;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FitnessDomainTest {

    private final StandardEvaluationFormeStrategy strategy = new StandardEvaluationFormeStrategy();

    @Test
    void devraitDetecterSurentrainementApresForteChargeEtGenererRecommandation() {
        ProfilForme profil = ProfilForme.creer(
                "ath-1",
                "Sami Trabelsi",
                new Morphologie(74.0, 180.0),
                new IndicateursPhysiologiques(58, 7, 6),
                strategy
        );

        assertThat(profil.getMorphologie().imc()).isEqualTo(22.8);
        assertThat(profil.getMorphologie().categorieImc()).isEqualTo("NORMAL");

        // Simule deux grosses seances recues depuis training-service
        profil.appliquerChargeSeance(700.0, "HIIT", strategy);
        profil.appliquerChargeSeance(750.0, "HIIT", strategy);

        assertThat(profil.getChargeCumulee()).isEqualTo(1450.0);
        assertThat(profil.getEvaluationActuelle().statutAptitude()).isEqualTo(StatutAptitude.SURENTRAINEMENT);
        assertThat(profil.getRecommandations()).isNotEmpty();

        // Recuperation
        profil.appliquerRecuperation(6, 1200.0, strategy);
        assertThat(profil.getEvaluationActuelle().statutAptitude()).isEqualTo(StatutAptitude.APTE);
    }
}
