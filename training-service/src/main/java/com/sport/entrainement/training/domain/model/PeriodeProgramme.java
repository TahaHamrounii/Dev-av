package com.sport.entrainement.training.domain.model;

import java.time.LocalDate;

/**
 * Value Object immuable representant la periode de validite d'un programme.
 */
public record PeriodeProgramme(LocalDate dateDebut, LocalDate dateFin) {
    public PeriodeProgramme {
        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates de debut et de fin sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit etre posterieure ou egale a la date de debut");
        }
    }
}
