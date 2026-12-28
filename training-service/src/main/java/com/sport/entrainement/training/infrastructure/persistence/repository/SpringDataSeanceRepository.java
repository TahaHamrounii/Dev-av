package com.sport.entrainement.training.infrastructure.persistence.repository;

import com.sport.entrainement.training.infrastructure.persistence.entity.SeanceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataSeanceRepository extends JpaRepository<SeanceJpaEntity, UUID> {
    List<SeanceJpaEntity> findByAthleteId(String athleteId);

    List<SeanceJpaEntity> findByProgrammeId(UUID programmeId);
}
