package com.sport.entrainement.fitness.interfaces.rest.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record EnregistrerBilanRequest(
        @DecimalMin("20.1") @DecimalMax("300.0")
        double poidsKg,
        @Min(30) @Max(130)
        int frequenceCardiaqueRepos,
        @Min(1) @Max(10)
        int qualiteSommeil,
        @Min(1) @Max(10)
        int niveauFatigue
) {
}
