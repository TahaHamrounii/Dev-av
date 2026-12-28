package com.sport.entrainement.fitness.infrastructure.messaging;

import com.sport.entrainement.fitness.application.service.FitnessApplicationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Consommateur asynchrone RabbitMQ ecoutant les evenements SeanceTermineeEvent
 * emis par training-service pour mettre a jour la charge cumulee et la fatigue.
 */
@Component
public class SeanceTermineeListener {

    private static final Logger log = LoggerFactory.getLogger(SeanceTermineeListener.class);
    private final FitnessApplicationService fitnessService;

    public SeanceTermineeListener(FitnessApplicationService fitnessService) {
        this.fitnessService = fitnessService;
    }

    @RabbitListener(queues = "${app.messaging.queue}")
    public void onSeanceTerminee(SeanceTermineePayload payload) {
        log.info("Reception evenement SeanceTermineeEvent via RabbitMQ pour athlete={}, charge={}, type={}",
                payload.athleteId(), payload.chargeScore(), payload.typeSeance());
        fitnessService.integrerChargeSeance(payload.athleteId(), payload.typeSeance(), payload.chargeScore());
    }

    public record SeanceTermineePayload(
            UUID seanceId,
            String athleteId,
            String typeSeance,
            int dureeMinutes,
            int intensiteRpe,
            double chargeScore,
            String categorieCharge,
            LocalDateTime termineeLe
    ) {
    }
}
