package com.sport.entrainement.fitness.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entite enfant representant une recommandation de recuperation generee par le domaine.
 */
public class RecommandationRecuperation {
    private final UUID id;
    private final LocalDateTime creeLe;
    private final String niveauAlerte;
    private final String message;

    public RecommandationRecuperation(UUID id, LocalDateTime creeLe, String niveauAlerte, String message) {
        this.id = id != null ? id : UUID.randomUUID();
        this.creeLe = creeLe != null ? creeLe : LocalDateTime.now();
        this.niveauAlerte = niveauAlerte;
        this.message = message;
    }

    public UUID getId() { return id; }
    public LocalDateTime getCreeLe() { return creeLe; }
    public String getNiveauAlerte() { return niveauAlerte; }
    public String getMessage() { return message; }
}
