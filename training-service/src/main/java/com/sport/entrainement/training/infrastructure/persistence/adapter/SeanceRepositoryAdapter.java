package com.sport.entrainement.training.infrastructure.persistence.adapter;

import com.sport.entrainement.training.domain.model.ChargeEntrainement;
import com.sport.entrainement.training.domain.model.Duree;
import com.sport.entrainement.training.domain.model.Exercice;
import com.sport.entrainement.training.domain.model.Intensite;
import com.sport.entrainement.training.domain.model.SeanceEntrainement;
import com.sport.entrainement.training.domain.port.out.SeanceRepository;
import com.sport.entrainement.training.infrastructure.persistence.entity.ExerciceJpaEntity;
import com.sport.entrainement.training.infrastructure.persistence.entity.SeanceJpaEntity;
import com.sport.entrainement.training.infrastructure.persistence.repository.SpringDataSeanceRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class SeanceRepositoryAdapter implements SeanceRepository {

    private final SpringDataSeanceRepository jpaRepository;

    public SeanceRepositoryAdapter(SpringDataSeanceRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public SeanceEntrainement save(SeanceEntrainement seance) {
        SeanceJpaEntity entity = new SeanceJpaEntity();
        entity.setId(seance.getId());
        entity.setAthleteId(seance.getAthleteId());
        entity.setProgrammeId(seance.getProgrammeId());
        entity.setTitre(seance.getTitre());
        entity.setType(seance.getType());
        entity.setDatePlanifiee(seance.getDatePlanifiee());
        entity.setDureeMinutes(seance.getDuree().minutes());
        entity.setIntensiteRpe(seance.getIntensite().niveau());
        entity.setStatut(seance.getStatut());
        if (seance.getChargeCalculee() != null) {
            entity.setChargeScore(seance.getChargeCalculee().score());
            entity.setChargeCategorie(seance.getChargeCalculee().categorie());
        }
        List<ExerciceJpaEntity> exEntities = seance.getExercices().stream()
                .map(ex -> new ExerciceJpaEntity(ex.getId(), ex.getNom(), ex.getSeries(), ex.getRepetitions(), ex.getPoidsKg()))
                .toList();
        entity.setExercices(new java.util.ArrayList<>(exEntities));

        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<SeanceEntrainement> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<SeanceEntrainement> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<SeanceEntrainement> findByAthleteId(String athleteId) {
        return jpaRepository.findByAthleteId(athleteId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<SeanceEntrainement> findByProgrammeId(UUID programmeId) {
        return jpaRepository.findByProgrammeId(programmeId).stream().map(this::toDomain).toList();
    }

    private SeanceEntrainement toDomain(SeanceJpaEntity e) {
        ChargeEntrainement charge = (e.getChargeScore() != null && e.getChargeCategorie() != null)
                ? new ChargeEntrainement(e.getChargeScore(), e.getChargeCategorie())
                : null;
        List<Exercice> exercices = e.getExercices().stream()
                .map(ex -> new Exercice(ex.getId(), ex.getNom(), ex.getSeries(), ex.getRepetitions(), ex.getPoidsKg()))
                .toList();
        return new SeanceEntrainement(
                e.getId(),
                e.getAthleteId(),
                e.getProgrammeId(),
                e.getTitre(),
                e.getType(),
                e.getDatePlanifiee(),
                new Duree(e.getDureeMinutes()),
                new Intensite(e.getIntensiteRpe()),
                e.getStatut(),
                charge,
                exercices
        );
    }
}
