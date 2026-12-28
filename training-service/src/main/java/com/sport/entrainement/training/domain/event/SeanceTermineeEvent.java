package com.sport.entrainement.training.domain.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Evenement de domaine emis lorsqu'une seance d'entrainement est terminee.
 * Consomme de maniere asynchrone par le microservice fitness-service via RabbitMQ.
 */
public record SeanceTermineeEvent(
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
