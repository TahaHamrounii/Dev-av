package com.sport.entrainement.fitness.domain.model;

import com.sport.entrainement.fitness.domain.strategy.EvaluationFormeStrategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Aggregate Root representant le profil de mise en forme et de recuperation d'un athlete.
 */
public class ProfilForme {
    private final UUID id;
    private final String athleteId;
    private final String nomAthlete;
    private Morphologie morphologie;
    private IndicateursPhysiologiques indicateursActuels;
    private double chargeCumulee;
    private EvaluationForme evaluationActuelle;
    private final List<BilanForme> bilans;
    private final List<RecommandationRecuperation> recommandations;

    public ProfilForme(
            UUID id,
            String athleteId,
            String nomAthlete,
            Morphologie morphologie,
            IndicateursPhysiologiques indicateursActuels,
            double chargeCumulee,
            EvaluationForme evaluationActuelle,
            List<BilanForme> bilans,
            List<RecommandationRecuperation> recommandations
    ) {
        if (athleteId == null || athleteId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de l'athlete est obligatoire");
        }
        if (nomAthlete == null || nomAthlete.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'athlete est obligatoire");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.athleteId = athleteId.trim();
        this.nomAthlete = nomAthlete.trim();
        this.morphologie = morphologie;
        this.indicateursActuels = indicateursActuels;
        this.chargeCumulee = Math.max(0.0, chargeCumulee);
        this.evaluationActuelle = evaluationActuelle;
        this.bilans = new ArrayList<>(bilans != null ? bilans : List.of());
        this.recommandations = new ArrayList<>(recommandations != null ? recommandations : List.of());
    }

    public static ProfilForme creer(
            String athleteId,
            String nomAthlete,
            Morphologie morphologie,
            IndicateursPhysiologiques indicateurs,
            EvaluationFormeStrategy strategy
    ) {
        EvaluationForme evaluation = strategy.evaluer(indicateurs, 0.0);
        ProfilForme profil = new ProfilForme(
                UUID.randomUUID(),
                athleteId,
                nomAthlete,
                morphologie,
                indicateurs,
                0.0,
                evaluation,
                List.of(),
                List.of()
        );
        profil.bilans.add(new BilanForme(UUID.randomUUID(), LocalDateTime.now(), morphologie.poidsKg(), indicateurs, evaluation.scoreForme()));
        profil.genererRecommandationSiNecessaire();
        return profil;
    }

    public void enregistrerBilan(double nouveauPoidsKg, IndicateursPhysiologiques nouveauxIndicateurs, EvaluationFormeStrategy strategy) {
        this.morphologie = new Morphologie(nouveauPoidsKg, this.morphologie.tailleCm());
        this.indicateursActuels = nouveauxIndicateurs;
        this.evaluationActuelle = strategy.evaluer(this.indicateursActuels, this.chargeCumulee);
        this.bilans.add(new BilanForme(UUID.randomUUID(), LocalDateTime.now(), nouveauPoidsKg, nouveauxIndicateurs, this.evaluationActuelle.scoreForme()));
        genererRecommandationSiNecessaire();
    }

    /**
     * Applique l'impact d'une seance terminee recue de maniere asynchrone depuis training-service.
     */
    public void appliquerChargeSeance(double chargeScore, String typeSeance, EvaluationFormeStrategy strategy) {
        if ("RECUPERATION".equalsIgnoreCase(typeSeance)) {
            appliquerRecuperation(2, chargeScore, strategy);
            return;
        }
        this.chargeCumulee = Math.round((this.chargeCumulee + Math.max(0.0, chargeScore)) * 10.0) / 10.0;
        int hausseFatigue = chargeScore >= 600 ? 2 : (chargeScore >= 250 ? 1 : 0);
        int nouvelleFatigue = Math.min(10, this.indicateursActuels.niveauFatigue() + hausseFatigue);
        this.indicateursActuels = new IndicateursPhysiologiques(
                this.indicateursActuels.frequenceCardiaqueRepos(),
                this.indicateursActuels.qualiteSommeil(),
                nouvelleFatigue
        );
        this.evaluationActuelle = strategy.evaluer(this.indicateursActuels, this.chargeCumulee);
        genererRecommandationSiNecessaire();
    }

    public void appliquerRecuperation(int gainFatigue, double reductionCharge, EvaluationFormeStrategy strategy) {
        int nouvelleFatigue = Math.max(1, this.indicateursActuels.niveauFatigue() - Math.max(1, gainFatigue));
        this.chargeCumulee = Math.max(0.0, Math.round((this.chargeCumulee - Math.max(0.0, reductionCharge)) * 10.0) / 10.0);
        this.indicateursActuels = new IndicateursPhysiologiques(
                this.indicateursActuels.frequenceCardiaqueRepos(),
                this.indicateursActuels.qualiteSommeil(),
                nouvelleFatigue
        );
        this.evaluationActuelle = strategy.evaluer(this.indicateursActuels, this.chargeCumulee);
    }

    private void genererRecommandationSiNecessaire() {
        if (this.evaluationActuelle.statutAptitude() == StatutAptitude.SURENTRAINEMENT) {
            this.recommandations.add(new RecommandationRecuperation(
                    UUID.randomUUID(),
                    LocalDateTime.now(),
                    "CRITIQUE",
                    this.evaluationActuelle.recommandation()
            ));
        } else if (this.evaluationActuelle.statutAptitude() == StatutAptitude.REPOS_RECOMMANDE) {
            this.recommandations.add(new RecommandationRecuperation(
                    UUID.randomUUID(),
                    LocalDateTime.now(),
                    "ATTENTION",
                    this.evaluationActuelle.recommandation()
            ));
        }
    }

    public UUID getId() { return id; }
    public String getAthleteId() { return athleteId; }
    public String getNomAthlete() { return nomAthlete; }
    public Morphologie getMorphologie() { return morphologie; }
    public IndicateursPhysiologiques getIndicateursActuels() { return indicateursActuels; }
    public double getChargeCumulee() { return chargeCumulee; }
    public EvaluationForme getEvaluationActuelle() { return evaluationActuelle; }
    public List<BilanForme> getBilans() { return Collections.unmodifiableList(bilans); }
    public List<RecommandationRecuperation> getRecommandations() { return Collections.unmodifiableList(recommandations); }
}
