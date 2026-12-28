package com.sport.entrainement.training.domain.port.out;

import com.sport.entrainement.training.domain.model.ProgrammeEntrainement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProgrammeRepository {
    ProgrammeEntrainement save(ProgrammeEntrainement programme);

    Optional<ProgrammeEntrainement> findById(UUID id);

    List<ProgrammeEntrainement> findAll();

    List<ProgrammeEntrainement> findByAthleteId(String athleteId);
}
