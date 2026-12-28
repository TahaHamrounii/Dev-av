package com.sport.entrainement.training.domain.port.out;

import com.sport.entrainement.training.domain.model.AptitudeAthlete;

/**
 * Port sortant (Architecture Hexagonale) pour consulter l'aptitude physique d'un athlete
 * aupres du Bounded Context Mise en Forme.
 */
public interface AptitudeAthletePort {
    AptitudeAthlete verifierAptitude(String athleteId);
}
