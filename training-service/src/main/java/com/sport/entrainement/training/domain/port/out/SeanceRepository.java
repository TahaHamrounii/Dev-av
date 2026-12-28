package com.sport.entrainement.training.domain.port.out;

import com.sport.entrainement.training.domain.model.SeanceEntrainement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SeanceRepository {
    SeanceEntrainement save(SeanceEntrainement seance);

    Optional<SeanceEntrainement> findById(UUID id);

    List<SeanceEntrainement> findAll();

    List<SeanceEntrainement> findByAthleteId(String athleteId);

    List<SeanceEntrainement> findByProgrammeId(UUID programmeId);
}
