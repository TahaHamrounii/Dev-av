package com.sport.entrainement.training.infrastructure.persistence.adapter;

import com.sport.entrainement.training.domain.model.PeriodeProgramme;
import com.sport.entrainement.training.domain.model.ProgrammeEntrainement;
import com.sport.entrainement.training.domain.port.out.ProgrammeRepository;
import com.sport.entrainement.training.infrastructure.persistence.entity.ProgrammeJpaEntity;
import com.sport.entrainement.training.infrastructure.persistence.repository.SpringDataProgrammeRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ProgrammeRepositoryAdapter implements ProgrammeRepository {

    private final SpringDataProgrammeRepository jpaRepository;

    public ProgrammeRepositoryAdapter(SpringDataProgrammeRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ProgrammeEntrainement save(ProgrammeEntrainement programme) {
        ProgrammeJpaEntity entity = new ProgrammeJpaEntity(
                programme.getId(),
                programme.getAthleteId(),
                programme.getTitre(),
                programme.getObjectif(),
                programme.getPeriode().dateDebut(),
                programme.getPeriode().dateFin(),
                programme.getStatut()
        );
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<ProgrammeEntrainement> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<ProgrammeEntrainement> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<ProgrammeEntrainement> findByAthleteId(String athleteId) {
        return jpaRepository.findByAthleteId(athleteId).stream().map(this::toDomain).toList();
    }

    private ProgrammeEntrainement toDomain(ProgrammeJpaEntity e) {
        return new ProgrammeEntrainement(
                e.getId(),
                e.getAthleteId(),
                e.getTitre(),
                e.getObjectif(),
                new PeriodeProgramme(e.getDateDebut(), e.getDateFin()),
                e.getStatut()
        );
    }
}
