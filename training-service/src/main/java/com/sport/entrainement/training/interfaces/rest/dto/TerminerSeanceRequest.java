package com.sport.entrainement.training.interfaces.rest.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record TerminerSeanceRequest(
        @Min(1) @Max(480)
        Integer dureeReelleMinutes,
        @Min(1) @Max(10)
        Integer intensiteReelleRpe
) {
}
