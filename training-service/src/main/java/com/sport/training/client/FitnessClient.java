package com.sport.training.client;

import com.sport.training.domain.TypeSeance;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Communication inter-services REST vers fitness-service (avec Fallback).
 */
@Component
public class FitnessClient {

    private final RestClient restClient;

    public FitnessClient(@Value("${fitness.service-url}") String fitnessUrl) {
        this.restClient = RestClient.builder().baseUrl(fitnessUrl).build();
    }

    public String getStatutAthlete(String athleteId) {
        try {
            Map<?, ?> body = restClient.get()
                    .uri("/api/profils/{id}", athleteId)
                    .retrieve()
                    .body(Map.class);
            if (body != null && body.get("statut") != null) {
                return body.get("statut").toString();
            }
        } catch (Exception ignored) {
            // Fallback si fitness-service indisponible ou profil inexistant
        }
        return "APTE";
    }

    public void notifierSeanceTerminee(String athleteId, TypeSeance type, double charge) {
        try {
            int deltaFatigue = (type == TypeSeance.RECUPERATION) ? -2 : (charge >= 400 ? 2 : 1);
            restClient.post()
                    .uri("/api/profils/{id}/fatigue", athleteId)
                    .body(Map.of("delta", deltaFatigue))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ignored) {
            // Mode degrade si fitness-service indisponible
        }
    }
}
