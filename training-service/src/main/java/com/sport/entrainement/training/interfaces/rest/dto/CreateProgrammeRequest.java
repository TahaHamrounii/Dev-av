package com.sport.entrainement.training.interfaces.rest.dto;

import com.sport.entrainement.training.domain.model.ObjectifEntrainement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateProgrammeRequest(
        @NotBlank(message = "L'identifiant de l'athlete est obligatoire")
        String athleteId,
        @NotBlank(message = "Le titre est obligatoire")
        String titre,
        @NotNull(message = "L'objectif est obligatoire")
        ObjectifEntrainement objectif,
        @NotNull(message = "La date de debut est obligatoire")
        LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin
) {
}
