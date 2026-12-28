package com.sport.entrainement.training;

import com.sport.entrainement.training.domain.event.SeanceTermineeEvent;
import com.sport.entrainement.training.domain.factory.SeanceFactory;
import com.sport.entrainement.training.domain.model.AptitudeAthlete;
import com.sport.entrainement.training.domain.model.Duree;
import com.sport.entrainement.training.domain.model.Exercice;
import com.sport.entrainement.training.domain.model.Intensite;
import com.sport.entrainement.training.domain.model.SeanceEntrainement;
import com.sport.entrainement.training.domain.model.StatutSeance;
import com.sport.entrainement.training.domain.model.TypeSeance;
import com.sport.entrainement.training.domain.strategy.CalculChargeStrategyResolver;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TrainingDomainTest {

    private final SeanceFactory factory = new SeanceFactory();
    private final CalculChargeStrategyResolver resolver = new CalculChargeStrategyResolver();

    @Test
    void devraitRefuserSeanceIntenseSiAthleteEnSurentrainement() {
        AptitudeAthlete surentraine = new AptitudeAthlete("ath-1", "SURENTRAINEMENT", 30, "Repos obligatoire", false);

        assertThatThrownBy(() -> factory.creerSeance(
                "ath-1",
                null,
                "HIIT Intense",
                TypeSeance.HIIT,
                LocalDateTime.now().plusDays(1),
                new Duree(45),
                new Intensite(9),
                List.of(),
                surentraine
        )).isInstanceOf(IllegalStateException.class)
          .hasMessageContaining("SURENTRAINEMENT");
    }

    @Test
    void devraitCalculerChargeEtEmettreEvenementATerminaison() {
        AptitudeAthlete apte = new AptitudeAthlete("ath-1", "APTE", 85, "Pret", false);
        SeanceEntrainement seance = factory.creerSeance(
                "ath-1",
                null,
                "Seance HIIT",
                TypeSeance.HIIT,
                LocalDateTime.now(),
                new Duree(40),
                new Intensite(8),
                List.of(new Exercice(UUID.randomUUID(), "Burpees", 4, 15, 0)),
                apte
        );

        seance.demarrer();
        assertThat(seance.getStatut()).isEqualTo(StatutSeance.EN_COURS);

        SeanceTermineeEvent event = seance.terminer(null, null, resolver.resolve(seance.getType()));

        assertThat(seance.getStatut()).isEqualTo(StatutSeance.TERMINEE);
        assertThat(seance.getChargeCalculee().score()).isEqualTo(464.0);
        assertThat(seance.getChargeCalculee().categorie()).isEqualTo("MODEREE");
        assertThat(event.athleteId()).isEqualTo("ath-1");
        assertThat(event.chargeScore()).isEqualTo(464.0);
    }
}
