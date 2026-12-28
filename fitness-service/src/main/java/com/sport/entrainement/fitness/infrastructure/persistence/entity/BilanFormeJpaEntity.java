package com.sport.entrainement.fitness.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "bilans_forme")
public class BilanFormeJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private LocalDateTime dateMesure;

    @Column(nullable = false)
    private double poidsKg;

    @Column(nullable = false)
    private int frequenceCardiaqueRepos;

    @Column(nullable = false)
    private int qualiteSommeil;

    @Column(nullable = false)
    private int niveauFatigue;

    @Column(nullable = false)
    private int scoreForme;

    public BilanFormeJpaEntity() {
    }

    public BilanFormeJpaEntity(UUID id, LocalDateTime dateMesure, double poidsKg,
                               int frequenceCardiaqueRepos, int qualiteSommeil,
                               int niveauFatigue, int scoreForme) {
        this.id = id;
        this.dateMesure = dateMesure;
        this.poidsKg = poidsKg;
        this.frequenceCardiaqueRepos = frequenceCardiaqueRepos;
        this.qualiteSommeil = qualiteSommeil;
        this.niveauFatigue = niveauFatigue;
        this.scoreForme = scoreForme;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public LocalDateTime getDateMesure() { return dateMesure; }
    public void setDateMesure(LocalDateTime dateMesure) { this.dateMesure = dateMesure; }
    public double getPoidsKg() { return poidsKg; }
    public void setPoidsKg(double poidsKg) { this.poidsKg = poidsKg; }
    public int getFrequenceCardiaqueRepos() { return frequenceCardiaqueRepos; }
    public void setFrequenceCardiaqueRepos(int frequenceCardiaqueRepos) { this.frequenceCardiaqueRepos = frequenceCardiaqueRepos; }
    public int getQualiteSommeil() { return qualiteSommeil; }
    public void setQualiteSommeil(int qualiteSommeil) { this.qualiteSommeil = qualiteSommeil; }
    public int getNiveauFatigue() { return niveauFatigue; }
    public void setNiveauFatigue(int niveauFatigue) { this.niveauFatigue = niveauFatigue; }
    public int getScoreForme() { return scoreForme; }
    public void setScoreForme(int scoreForme) { this.scoreForme = scoreForme; }
}
