package com.sport.entrainement.training.infrastructure.client;

import com.sport.entrainement.training.domain.model.AptitudeAthlete;
import com.sport.entrainement.training.domain.port.out.AptitudeAthletePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Adaptateur HTTP synchrone (Anti-Corruption Layer + Fallback) vers fitness-service.
 */
@Component
public class FitnessAptitudeClientAdapter implements AptitudeAthletePort {

    private static final Logger log = LoggerFactory.getLogger(FitnessAptitudeClientAdapter.class);
    private final RestClient fitnessRestClient;

    public FitnessAptitudeClientAdapter(RestClient fitnessRestClient) {
        this.fitnessRestClient = fitnessRestClient;
    }

    @Override
    public AptitudeAthlete verifierAptitude(String athleteId) {
        try {
            ExternalAptitudeResponse response = fitnessRestClient.get()
                    .uri("/api/fitness/profils/{athleteId}/aptitude", athleteId)
                    .retrieve()
                    .body(ExternalAptitudeResponse.class);

            if (response != null) {
                return new AptitudeAthlete(
                        response.athleteId(),
                        response.statutAptitude(),
                        response.scoreForme(),
                        response.recommandation(),
                        false
                );
            }
        } catch (Exception ex) {
            log.warn("Fitness-service indisponible ou profil absent pour athlete={}, application du fallback: {}",
                    athleteId, ex.getMessage());
        }

        // Pattern Fallback : n'empeche pas la planification si fitness-service est hors ligne ou sans profil
        return new AptitudeAthlete(
                athleteId,
                "APTE",
                75,
                "Mode degrade : profil de mise en forme non disponible, aptitude par defaut appliquee.",
                true
        );
    }

    private record ExternalAptitudeResponse(
            String athleteId,
            String statutAptitude,
            int scoreForme,
            String recommandation
    ) {
    }
}
