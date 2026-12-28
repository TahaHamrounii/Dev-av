package com.sport.entrainement.fitness.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recommandations_recuperation")
public class RecommandationJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private LocalDateTime creeLe;

    @Column(nullable = false)
    private String niveauAlerte;

    @Column(nullable = false, length = 500)
    private String message;

    public RecommandationJpaEntity() {
    }

    public RecommandationJpaEntity(UUID id, LocalDateTime creeLe, String niveauAlerte, String message) {
        this.id = id;
        this.creeLe = creeLe;
        this.niveauAlerte = niveauAlerte;
        this.message = message;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public LocalDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(LocalDateTime creeLe) { this.creeLe = creeLe; }
    public String getNiveauAlerte() { return niveauAlerte; }
    public void setNiveauAlerte(String niveauAlerte) { this.niveauAlerte = niveauAlerte; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
