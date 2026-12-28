package com.sport.entrainement.fitness.interfaces.rest.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateProfilRequest(
        @NotBlank(message = "L'identifiant de l'athlete est obligatoire")
        String athleteId,
        @NotBlank(message = "Le nom de l'athlete est obligatoire")
        String nomAthlete,
        @DecimalMin("20.1") @DecimalMax("300.0")
        double poidsKg,
        @DecimalMin("100.0") @DecimalMax("250.0")
        double tailleCm,
        @Min(30) @Max(130)
        int frequenceCardiaqueRepos,
        @Min(1) @Max(10)
        int qualiteSommeil,
        @Min(1) @Max(10)
        int niveauFatigue
) {
}
