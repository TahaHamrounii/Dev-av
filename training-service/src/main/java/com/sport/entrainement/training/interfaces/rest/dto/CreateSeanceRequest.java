package com.sport.entrainement.training.interfaces.rest.dto;

import com.sport.entrainement.training.domain.model.TypeSeance;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CreateSeanceRequest(
        @NotBlank(message = "L'identifiant de l'athlete est obligatoire")
        String athleteId,
        UUID programmeId,
        @NotBlank(message = "Le titre est obligatoire")
        String titre,
        @NotNull(message = "Le type de seance est obligatoire")
        TypeSeance type,
        @NotNull(message = "La date planifiee est obligatoire")
        LocalDateTime datePlanifiee,
        @Min(1) @Max(480)
        int dureeMinutes,
        @Min(1) @Max(10)
        int intensiteRpe,
        @Valid
        List<ExerciceRequest> exercices
) {
}
