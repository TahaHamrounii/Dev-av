package com.sport.entrainement.training.interfaces.rest.dto;

import com.sport.entrainement.training.domain.model.ObjectifEntrainement;
import com.sport.entrainement.training.domain.model.ProgrammeEntrainement;
import com.sport.entrainement.training.domain.model.StatutProgramme;

import java.time.LocalDate;
import java.util.UUID;

public record ProgrammeResponse(
        UUID id,
        String athleteId,
        String titre,
        ObjectifEntrainement objectif,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutProgramme statut
) {
    public static ProgrammeResponse fromDomain(ProgrammeEntrainement p) {
        return new ProgrammeResponse(
                p.getId(),
                p.getAthleteId(),
                p.getTitre(),
                p.getObjectif(),
                p.getPeriode().dateDebut(),
                p.getPeriode().dateFin(),
                p.getStatut()
        );
    }
}
