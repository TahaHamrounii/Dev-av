package com.sport.entrainement.training.domain.factory;

import com.sport.entrainement.training.domain.model.AptitudeAthlete;
import com.sport.entrainement.training.domain.model.Duree;
import com.sport.entrainement.training.domain.model.Exercice;
import com.sport.entrainement.training.domain.model.Intensite;
import com.sport.entrainement.training.domain.model.SeanceEntrainement;
import com.sport.entrainement.training.domain.model.StatutSeance;
import com.sport.entrainement.training.domain.model.TypeSeance;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Pattern Factory : encapsule la creation d'une SeanceEntrainement et applique
 * la regle metier de securite liee au surentrainement de l'athlete.
 */
public class SeanceFactory {

    public SeanceEntrainement creerSeance(
            String athleteId,
            UUID programmeId,
            String titre,
            TypeSeance type,
            LocalDateTime datePlanifiee,
            Duree duree,
            Intensite intensite,
            List<Exercice> exercices,
            AptitudeAthlete aptitude
    ) {
        if (aptitude != null
                && aptitude.estEnSurentrainement()
                && type != TypeSeance.RECUPERATION
                && intensite.estElevee()) {
            throw new IllegalStateException(
                    "Planification refusee : l'athlete " + athleteId
                            + " est en etat de SURENTRAINEMENT (score=" + aptitude.scoreForme()
                            + "). Planifiez une seance de RECUPERATION ou reduisez l'intensite (< 7)."
            );
        }

        return new SeanceEntrainement(
                UUID.randomUUID(),
                athleteId,
                programmeId,
                titre,
                type,
                datePlanifiee,
                duree,
                intensite,
                StatutSeance.PLANIFIEE,
                null,
                exercices
        );
    }
}
