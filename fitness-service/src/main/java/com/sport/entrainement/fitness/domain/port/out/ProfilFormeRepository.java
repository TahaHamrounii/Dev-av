package com.sport.entrainement.fitness.domain.port.out;

import com.sport.entrainement.fitness.domain.model.ProfilForme;

import java.util.List;
import java.util.Optional;

public interface ProfilFormeRepository {
    ProfilForme save(ProfilForme profil);

    Optional<ProfilForme> findByAthleteId(String athleteId);

    List<ProfilForme> findAll();

    boolean existsByAthleteId(String athleteId);
}
