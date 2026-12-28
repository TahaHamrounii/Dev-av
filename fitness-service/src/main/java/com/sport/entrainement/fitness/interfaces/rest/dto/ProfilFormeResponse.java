package com.sport.entrainement.fitness.interfaces.rest.dto;

import com.sport.entrainement.fitness.domain.model.BilanForme;
import com.sport.entrainement.fitness.domain.model.ProfilForme;
import com.sport.entrainement.fitness.domain.model.RecommandationRecuperation;
import com.sport.entrainement.fitness.domain.model.StatutAptitude;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ProfilFormeResponse(
        UUID id,
        String athleteId,
        String nomAthlete,
        double poidsKg,
        double tailleCm,
        double imc,
        String categorieImc,
        int frequenceCardiaqueRepos,
        int qualiteSommeil,
        int niveauFatigue,
        double chargeCumulee,
        int scoreForme,
        StatutAptitude statutAptitude,
        String recommandationActuelle,
        List<BilanDto> bilans,
        List<RecommandationDto> recommandations
) {
    public record BilanDto(
            UUID id,
            LocalDateTime dateMesure,
            double poidsKg,
            int frequenceCardiaqueRepos,
            int qualiteSommeil,
            int niveauFatigue,
            int scoreForme
    ) {
        public static BilanDto fromDomain(BilanForme b) {
            return new BilanDto(
                    b.getId(),
                    b.getDateMesure(),
                    b.getPoidsKg(),
                    b.getIndicateurs().frequenceCardiaqueRepos(),
                    b.getIndicateurs().qualiteSommeil(),
                    b.getIndicateurs().niveauFatigue(),
                    b.getScoreForme()
            );
        }
    }

    public record RecommandationDto(
            UUID id,
            LocalDateTime creeLe,
            String niveauAlerte,
            String message
    ) {
        public static RecommandationDto fromDomain(RecommandationRecuperation r) {
            return new RecommandationDto(r.getId(), r.getCreeLe(), r.getNiveauAlerte(), r.getMessage());
        }
    }

    public static ProfilFormeResponse fromDomain(ProfilForme p) {
        return new ProfilFormeResponse(
                p.getId(),
                p.getAthleteId(),
                p.getNomAthlete(),
                p.getMorphologie().poidsKg(),
                p.getMorphologie().tailleCm(),
                p.getMorphologie().imc(),
                p.getMorphologie().categorieImc(),
                p.getIndicateursActuels().frequenceCardiaqueRepos(),
                p.getIndicateursActuels().qualiteSommeil(),
                p.getIndicateursActuels().niveauFatigue(),
                p.getChargeCumulee(),
                p.getEvaluationActuelle().scoreForme(),
                p.getEvaluationActuelle().statutAptitude(),
                p.getEvaluationActuelle().recommandation(),
                p.getBilans().stream().map(BilanDto::fromDomain).toList(),
                p.getRecommandations().stream().map(RecommandationDto::fromDomain).toList()
        );
    }
}
