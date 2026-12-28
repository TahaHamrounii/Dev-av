package com.sport.entrainement.training.application.service;

import com.sport.entrainement.training.domain.event.SeanceTermineeEvent;
import com.sport.entrainement.training.domain.exception.ResourceNotFoundException;
import com.sport.entrainement.training.domain.factory.SeanceFactory;
import com.sport.entrainement.training.domain.model.AptitudeAthlete;
import com.sport.entrainement.training.domain.model.Duree;
import com.sport.entrainement.training.domain.model.Exercice;
import com.sport.entrainement.training.domain.model.Intensite;
import com.sport.entrainement.training.domain.model.SeanceEntrainement;
import com.sport.entrainement.training.domain.model.TypeSeance;
import com.sport.entrainement.training.domain.port.out.AptitudeAthletePort;
import com.sport.entrainement.training.domain.port.out.ProgrammeRepository;
import com.sport.entrainement.training.domain.port.out.SeanceRepository;
import com.sport.entrainement.training.domain.port.out.TrainingEventPublisher;
import com.sport.entrainement.training.domain.strategy.CalculChargeStrategy;
import com.sport.entrainement.training.domain.strategy.CalculChargeStrategyResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SeanceApplicationService {

    private final SeanceRepository seanceRepository;
    private final ProgrammeRepository programmeRepository;
    private final AptitudeAthletePort aptitudeAthletePort;
    private final TrainingEventPublisher eventPublisher;
    private final SeanceFactory seanceFactory;
    private final CalculChargeStrategyResolver strategyResolver;

    public SeanceApplicationService(
            SeanceRepository seanceRepository,
            ProgrammeRepository programmeRepository,
            AptitudeAthletePort aptitudeAthletePort,
            TrainingEventPublisher eventPublisher,
            SeanceFactory seanceFactory,
            CalculChargeStrategyResolver strategyResolver
    ) {
        this.seanceRepository = seanceRepository;
        this.programmeRepository = programmeRepository;
        this.aptitudeAthletePort = aptitudeAthletePort;
        this.eventPublisher = eventPublisher;
        this.seanceFactory = seanceFactory;
        this.strategyResolver = strategyResolver;
    }

    public PlanificationResult planifierSeance(
            String athleteId,
            UUID programmeId,
            String titre,
            TypeSeance type,
            LocalDateTime datePlanifiee,
            int dureeMinutes,
            int intensiteRpe,
            List<Exercice> exercices
    ) {
        if (programmeId != null && programmeRepository.findById(programmeId).isEmpty()) {
            throw new ResourceNotFoundException("Programme introuvable : " + programmeId);
        }

        // Communication synchrone REST avec fitness-service via le port AptitudeAthletePort (ACL)
        AptitudeAthlete aptitude = aptitudeAthletePort.verifierAptitude(athleteId);

        SeanceEntrainement seance = seanceFactory.creerSeance(
                athleteId,
                programmeId,
                titre,
                type,
                datePlanifiee,
                new Duree(dureeMinutes),
                new Intensite(intensiteRpe),
                exercices,
                aptitude
        );

        SeanceEntrainement saved = seanceRepository.save(seance);
        return new PlanificationResult(saved, aptitude);
    }

    @Transactional(readOnly = true)
    public List<SeanceEntrainement> listerSeances(String athleteId, UUID programmeId) {
        if (programmeId != null) {
            return seanceRepository.findByProgrammeId(programmeId);
        }
        if (athleteId != null && !athleteId.isBlank()) {
            return seanceRepository.findByAthleteId(athleteId);
        }
        return seanceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public SeanceEntrainement obtenirSeance(UUID id) {
        return seanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seance introuvable : " + id));
    }

    public SeanceEntrainement ajouterExercice(UUID seanceId, Exercice exercice) {
        SeanceEntrainement seance = obtenirSeance(seanceId);
        seance.ajouterExercice(exercice);
        return seanceRepository.save(seance);
    }

    public SeanceEntrainement demarrerSeance(UUID id) {
        SeanceEntrainement seance = obtenirSeance(id);
        seance.demarrer();
        return seanceRepository.save(seance);
    }

    public SeanceEntrainement terminerSeance(UUID id, Integer dureeReelleMinutes, Integer intensiteReelleRpe) {
        SeanceEntrainement seance = obtenirSeance(id);
        CalculChargeStrategy strategy = strategyResolver.resolve(seance.getType());

        Duree duree = dureeReelleMinutes != null ? new Duree(dureeReelleMinutes) : null;
        Intensite intensite = intensiteReelleRpe != null ? new Intensite(intensiteReelleRpe) : null;

        SeanceTermineeEvent event = seance.terminer(duree, intensite, strategy);
        SeanceEntrainement saved = seanceRepository.save(seance);

        // Communication asynchrone Event-Driven vers fitness-service (RabbitMQ)
        eventPublisher.publierSeanceTerminee(event);
        return saved;
    }

    public SeanceEntrainement annulerSeance(UUID id) {
        SeanceEntrainement seance = obtenirSeance(id);
        seance.annuler();
        return seanceRepository.save(seance);
    }

    public record PlanificationResult(SeanceEntrainement seance, AptitudeAthlete aptitudeVerifiee) {
    }
}
