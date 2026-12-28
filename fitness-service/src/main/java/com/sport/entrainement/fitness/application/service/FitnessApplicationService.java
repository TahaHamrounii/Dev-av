package com.sport.entrainement.fitness.application.service;

import com.sport.entrainement.fitness.domain.exception.ResourceNotFoundException;
import com.sport.entrainement.fitness.domain.model.IndicateursPhysiologiques;
import com.sport.entrainement.fitness.domain.model.Morphologie;
import com.sport.entrainement.fitness.domain.model.ProfilForme;
import com.sport.entrainement.fitness.domain.port.out.ProfilFormeRepository;
import com.sport.entrainement.fitness.domain.strategy.EvaluationFormeStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FitnessApplicationService {

    private final ProfilFormeRepository profilRepository;
    private final EvaluationFormeStrategy evaluationStrategy;

    public FitnessApplicationService(
            ProfilFormeRepository profilRepository,
            EvaluationFormeStrategy evaluationStrategy
    ) {
        this.profilRepository = profilRepository;
        this.evaluationStrategy = evaluationStrategy;
    }

    public ProfilForme creerProfil(
            String athleteId,
            String nomAthlete,
            double poidsKg,
            double tailleCm,
            int frequenceCardiaqueRepos,
            int qualiteSommeil,
            int niveauFatigue
    ) {
        if (profilRepository.existsByAthleteId(athleteId)) {
            throw new IllegalStateException("Un profil de mise en forme existe deja pour l'athlete : " + athleteId);
        }

        ProfilForme profil = ProfilForme.creer(
                athleteId,
                nomAthlete,
                new Morphologie(poidsKg, tailleCm),
                new IndicateursPhysiologiques(frequenceCardiaqueRepos, qualiteSommeil, niveauFatigue),
                evaluationStrategy
        );
        return profilRepository.save(profil);
    }

    @Transactional(readOnly = true)
    public List<ProfilForme> listerProfils() {
        return profilRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ProfilForme obtenirProfil(String athleteId) {
        return profilRepository.findByAthleteId(athleteId)
                .orElseThrow(() -> new ResourceNotFoundException("Profil de mise en forme introuvable pour athlete : " + athleteId));
    }

    public ProfilForme enregistrerBilan(
            String athleteId,
            double poidsKg,
            int frequenceCardiaqueRepos,
            int qualiteSommeil,
            int niveauFatigue
    ) {
        ProfilForme profil = obtenirProfil(athleteId);
        profil.enregistrerBilan(
                poidsKg,
                new IndicateursPhysiologiques(frequenceCardiaqueRepos, qualiteSommeil, niveauFatigue),
                evaluationStrategy
        );
        return profilRepository.save(profil);
    }

    public ProfilForme enregistrerRecuperation(String athleteId, int joursRepos) {
        ProfilForme profil = obtenirProfil(athleteId);
        int gainFatigue = Math.max(1, joursRepos * 2);
        double reductionCharge = Math.max(150.0, joursRepos * 250.0);
        profil.appliquerRecuperation(gainFatigue, reductionCharge, evaluationStrategy);
        return profilRepository.save(profil);
    }

    /**
     * Appele lors de la reception asynchrone de l'evenement SeanceTermineeEvent via RabbitMQ.
     */
    public ProfilForme integrerChargeSeance(String athleteId, String typeSeance, double chargeScore) {
        ProfilForme profil = profilRepository.findByAthleteId(athleteId)
                .orElseGet(() -> ProfilForme.creer(
                        athleteId,
                        "Athlete " + athleteId,
                        new Morphologie(70.0, 175.0),
                        new IndicateursPhysiologiques(60, 7, 3),
                        evaluationStrategy
                ));
        profil.appliquerChargeSeance(chargeScore, typeSeance, evaluationStrategy);
        return profilRepository.save(profil);
    }
}
