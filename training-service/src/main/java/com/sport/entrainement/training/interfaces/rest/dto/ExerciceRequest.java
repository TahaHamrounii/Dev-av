package com.sport.entrainement.training.interfaces.rest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ExerciceRequest(
        @NotBlank(message = "Le nom de l'exercice est obligatoire")
        String nom,
        @Min(value = 1, message = "Au moins 1 serie requise")
        int series,
        @Min(value = 1, message = "Au moins 1 repetition requise")
        int repetitions,
        @Min(value = 0, message = "Le poids doit etre positif ou nul")
        double poidsKg
) {
}
