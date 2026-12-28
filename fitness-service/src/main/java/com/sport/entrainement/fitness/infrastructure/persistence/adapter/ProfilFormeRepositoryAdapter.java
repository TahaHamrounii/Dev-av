package com.sport.entrainement.fitness.infrastructure.persistence.adapter;

import com.sport.entrainement.fitness.domain.model.BilanForme;
import com.sport.entrainement.fitness.domain.model.EvaluationForme;
import com.sport.entrainement.fitness.domain.model.IndicateursPhysiologiques;
import com.sport.entrainement.fitness.domain.model.Morphologie;
import com.sport.entrainement.fitness.domain.model.ProfilForme;
import com.sport.entrainement.fitness.domain.model.RecommandationRecuperation;
import com.sport.entrainement.fitness.domain.port.out.ProfilFormeRepository;
import com.sport.entrainement.fitness.infrastructure.persistence.entity.BilanFormeJpaEntity;
import com.sport.entrainement.fitness.infrastructure.persistence.entity.ProfilFormeJpaEntity;
import com.sport.entrainement.fitness.infrastructure.persistence.entity.RecommandationJpaEntity;
import com.sport.entrainement.fitness.infrastructure.persistence.repository.SpringDataProfilFormeRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class ProfilFormeRepositoryAdapter implements ProfilFormeRepository {

    private final SpringDataProfilFormeRepository jpaRepository;

    public ProfilFormeRepositoryAdapter(SpringDataProfilFormeRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ProfilForme save(ProfilForme profil) {
        ProfilFormeJpaEntity entity = new ProfilFormeJpaEntity();
        entity.setId(profil.getId());
        entity.setAthleteId(profil.getAthleteId());
        entity.setNomAthlete(profil.getNomAthlete());
        entity.setPoidsKg(profil.getMorphologie().poidsKg());
        entity.setTailleCm(profil.getMorphologie().tailleCm());
        entity.setFrequenceCardiaqueRepos(profil.getIndicateursActuels().frequenceCardiaqueRepos());
        entity.setQualiteSommeil(profil.getIndicateursActuels().qualiteSommeil());
        entity.setNiveauFatigue(profil.getIndicateursActuels().niveauFatigue());
        entity.setChargeCumulee(profil.getChargeCumulee());
        entity.setScoreForme(profil.getEvaluationActuelle().scoreForme());
        entity.setStatutAptitude(profil.getEvaluationActuelle().statutAptitude());
        entity.setRecommandationActuelle(profil.getEvaluationActuelle().recommandation());

        entity.setBilans(new ArrayList<>(profil.getBilans().stream()
                .map(b -> new BilanFormeJpaEntity(
                        b.getId(),
                        b.getDateMesure(),
                        b.getPoidsKg(),
                        b.getIndicateurs().frequenceCardiaqueRepos(),
                        b.getIndicateurs().qualiteSommeil(),
                        b.getIndicateurs().niveauFatigue(),
                        b.getScoreForme()
                )).toList()));

        entity.setRecommandations(new ArrayList<>(profil.getRecommandations().stream()
                .map(r -> new RecommandationJpaEntity(r.getId(), r.getCreeLe(), r.getNiveauAlerte(), r.getMessage()))
                .toList()));

        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<ProfilForme> findByAthleteId(String athleteId) {
        return jpaRepository.findByAthleteId(athleteId).map(this::toDomain);
    }

    @Override
    public List<ProfilForme> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByAthleteId(String athleteId) {
        return jpaRepository.existsByAthleteId(athleteId);
    }

    private ProfilForme toDomain(ProfilFormeJpaEntity e) {
        List<BilanForme> bilans = e.getBilans().stream()
                .map(b -> new BilanForme(
                        b.getId(),
                        b.getDateMesure(),
                        b.getPoidsKg(),
                        new IndicateursPhysiologiques(b.getFrequenceCardiaqueRepos(), b.getQualiteSommeil(), b.getNiveauFatigue()),
                        b.getScoreForme()
                )).toList();

        List<RecommandationRecuperation> recommandations = e.getRecommandations().stream()
                .map(r -> new RecommandationRecuperation(r.getId(), r.getCreeLe(), r.getNiveauAlerte(), r.getMessage()))
                .toList();

        return new ProfilForme(
                e.getId(),
                e.getAthleteId(),
                e.getNomAthlete(),
                new Morphologie(e.getPoidsKg(), e.getTailleCm()),
                new IndicateursPhysiologiques(e.getFrequenceCardiaqueRepos(), e.getQualiteSommeil(), e.getNiveauFatigue()),
                e.getChargeCumulee(),
                new EvaluationForme(e.getScoreForme(), e.getStatutAptitude(), e.getRecommandationActuelle()),
                bilans,
                recommandations
        );
    }
}
