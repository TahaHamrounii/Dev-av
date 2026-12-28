package com.sport.entrainement.training.infrastructure.persistence.repository;

import com.sport.entrainement.training.infrastructure.persistence.entity.ProgrammeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataProgrammeRepository extends JpaRepository<ProgrammeJpaEntity, UUID> {
    List<ProgrammeJpaEntity> findByAthleteId(String athleteId);
}
