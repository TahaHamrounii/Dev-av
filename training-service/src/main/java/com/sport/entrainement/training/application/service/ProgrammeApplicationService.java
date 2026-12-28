package com.sport.entrainement.training.application.service;

import com.sport.entrainement.training.domain.exception.ResourceNotFoundException;
import com.sport.entrainement.training.domain.model.ObjectifEntrainement;
import com.sport.entrainement.training.domain.model.PeriodeProgramme;
import com.sport.entrainement.training.domain.model.ProgrammeEntrainement;
import com.sport.entrainement.training.domain.model.StatutProgramme;
import com.sport.entrainement.training.domain.port.out.ProgrammeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProgrammeApplicationService {

    private final ProgrammeRepository programmeRepository;

    public ProgrammeApplicationService(ProgrammeRepository programmeRepository) {
        this.programmeRepository = programmeRepository;
    }

    public ProgrammeEntrainement creerProgramme(
            String athleteId,
            String titre,
            ObjectifEntrainement objectif,
            LocalDate dateDebut,
            LocalDate dateFin
    ) {
        ProgrammeEntrainement programme = new ProgrammeEntrainement(
                UUID.randomUUID(),
                athleteId,
                titre,
                objectif,
                new PeriodeProgramme(dateDebut, dateFin),
                StatutProgramme.ACTIF
        );
        return programmeRepository.save(programme);
    }

    @Transactional(readOnly = true)
    public List<ProgrammeEntrainement> listerProgrammes(String athleteId) {
        if (athleteId != null && !athleteId.isBlank()) {
            return programmeRepository.findByAthleteId(athleteId);
        }
        return programmeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ProgrammeEntrainement obtenirProgramme(UUID id) {
        return programmeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Programme introuvable : " + id));
    }

    public ProgrammeEntrainement terminerProgramme(UUID id) {
        ProgrammeEntrainement programme = obtenirProgramme(id);
        programme.terminer();
        return programmeRepository.save(programme);
    }
}
