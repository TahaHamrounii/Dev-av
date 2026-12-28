package com.sport.entrainement.fitness.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entite enfant representant un bilan periodique de condition physique.
 */
public class BilanForme {
    private final UUID id;
    private final LocalDateTime dateMesure;
    private final double poidsKg;
    private final IndicateursPhysiologiques indicateurs;
    private final int scoreForme;

    public BilanForme(UUID id, LocalDateTime dateMesure, double poidsKg,
                      IndicateursPhysiologiques indicateurs, int scoreForme) {
        this.id = id != null ? id : UUID.randomUUID();
        this.dateMesure = dateMesure != null ? dateMesure : LocalDateTime.now();
        this.poidsKg = poidsKg;
        this.indicateurs = indicateurs;
        this.scoreForme = scoreForme;
    }

    public UUID getId() { return id; }
    public LocalDateTime getDateMesure() { return dateMesure; }
    public double getPoidsKg() { return poidsKg; }
    public IndicateursPhysiologiques getIndicateurs() { return indicateurs; }
    public int getScoreForme() { return scoreForme; }
}
