package com.sport.entrainement.fitness.infrastructure.persistence.repository;

import com.sport.entrainement.fitness.infrastructure.persistence.entity.ProfilFormeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataProfilFormeRepository extends JpaRepository<ProfilFormeJpaEntity, UUID> {
    Optional<ProfilFormeJpaEntity> findByAthleteId(String athleteId);

    boolean existsByAthleteId(String athleteId);
}
