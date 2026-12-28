package com.sport.entrainement.training.interfaces.rest.dto;

import com.sport.entrainement.training.domain.model.AptitudeAthlete;
import com.sport.entrainement.training.domain.model.ChargeEntrainement;
import com.sport.entrainement.training.domain.model.Exercice;
import com.sport.entrainement.training.domain.model.SeanceEntrainement;
import com.sport.entrainement.training.domain.model.StatutSeance;
import com.sport.entrainement.training.domain.model.TypeSeance;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record SeanceResponse(
        UUID id,
        String athleteId,
        UUID programmeId,
        String titre,
        TypeSeance type,
        LocalDateTime datePlanifiee,
        int dureeMinutes,
        int intensiteRpe,
        StatutSeance statut,
        ChargeEntrainement chargeCalculee,
        List<ExerciceDto> exercices,
        AptitudeAthlete aptitudeVerifiee
) {
    public record ExerciceDto(UUID id, String nom, int series, int repetitions, double poidsKg) {
        public static ExerciceDto fromDomain(Exercice e) {
            return new ExerciceDto(e.getId(), e.getNom(), e.getSeries(), e.getRepetitions(), e.getPoidsKg());
        }
    }

    public static SeanceResponse fromDomain(SeanceEntrainement s, AptitudeAthlete aptitude) {
        return new SeanceResponse(
                s.getId(),
                s.getAthleteId(),
                s.getProgrammeId(),
                s.getTitre(),
                s.getType(),
                s.getDatePlanifiee(),
                s.getDuree().minutes(),
                s.getIntensite().niveau(),
                s.getStatut(),
                s.getChargeCalculee(),
                s.getExercices().stream().map(ExerciceDto::fromDomain).toList(),
                aptitude
        );
    }

    public static SeanceResponse fromDomain(SeanceEntrainement s) {
        return fromDomain(s, null);
    }
}
