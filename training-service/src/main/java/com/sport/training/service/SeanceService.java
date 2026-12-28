package com.sport.training.service;

import com.sport.training.client.FitnessClient;
import com.sport.training.domain.Seance;
import com.sport.training.domain.SeanceFactory;
import com.sport.training.domain.SeanceTermineeEvent;
import com.sport.training.domain.TypeSeance;
import com.sport.training.repository.SeanceRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeanceService {

    private final SeanceRepository repository;
    private final FitnessClient fitnessClient;
    private final ApplicationEventPublisher eventPublisher;

    public SeanceService(SeanceRepository repository, FitnessClient fitnessClient, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.fitnessClient = fitnessClient;
        this.eventPublisher = eventPublisher;
    }

    public Seance planifier(String athleteId, TypeSeance type, int dureeMinutes, int intensite) {
        String statutAthlete = fitnessClient.getStatutAthlete(athleteId);
        Seance seance = SeanceFactory.creer(athleteId, type, dureeMinutes, intensite, statutAthlete);
        return repository.save(seance);
    }

    public List<Seance> lister(String athleteId) {
        return (athleteId != null && !athleteId.isBlank())
                ? repository.findByAthleteId(athleteId)
                : repository.findAll();
    }

    public Seance terminer(Long id) {
        Seance seance = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Seance introuvable : " + id));
        SeanceTermineeEvent event = seance.terminer();
        Seance saved = repository.save(seance);
        eventPublisher.publishEvent(event);
        return saved;
    }

    /**
     * Pattern Observer (Spring EventListener) : notifie fitness-service apres fin de seance.
     */
    @EventListener
    public void onSeanceTerminee(SeanceTermineeEvent event) {
        fitnessClient.notifierSeanceTerminee(event.athleteId(), event.type(), event.charge());
    }
}
