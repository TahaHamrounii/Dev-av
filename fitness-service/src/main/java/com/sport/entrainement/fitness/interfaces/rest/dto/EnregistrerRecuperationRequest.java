package com.sport.entrainement.fitness.interfaces.rest.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record EnregistrerRecuperationRequest(
        @Min(1) @Max(14)
        int joursRepos
) {
}
