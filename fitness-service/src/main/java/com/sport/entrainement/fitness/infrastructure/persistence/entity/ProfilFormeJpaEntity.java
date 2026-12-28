package com.sport.entrainement.fitness.infrastructure.persistence.entity;

import com.sport.entrainement.fitness.domain.model.StatutAptitude;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "profils_forme")
public class ProfilFormeJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String athleteId;

    @Column(nullable = false)
    private String nomAthlete;

    @Column(nullable = false)
    private double poidsKg;

    @Column(nullable = false)
    private double tailleCm;

    @Column(nullable = false)
    private int frequenceCardiaqueRepos;

    @Column(nullable = false)
    private int qualiteSommeil;

    @Column(nullable = false)
    private int niveauFatigue;

    @Column(nullable = false)
    private double chargeCumulee;

    @Column(nullable = false)
    private int scoreForme;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutAptitude statutAptitude;

    @Column(nullable = false, length = 500)
    private String recommandationActuelle;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "profil_id")
    private List<BilanFormeJpaEntity> bilans = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "profil_id")
    private List<RecommandationJpaEntity> recommandations = new ArrayList<>();

    public ProfilFormeJpaEntity() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getAthleteId() { return athleteId; }
    public void setAthleteId(String athleteId) { this.athleteId = athleteId; }
    public String getNomAthlete() { return nomAthlete; }
    public void setNomAthlete(String nomAthlete) { this.nomAthlete = nomAthlete; }
    public double getPoidsKg() { return poidsKg; }
    public void setPoidsKg(double poidsKg) { this.poidsKg = poidsKg; }
    public double getTailleCm() { return tailleCm; }
    public void setTailleCm(double tailleCm) { this.tailleCm = tailleCm; }
    public int getFrequenceCardiaqueRepos() { return frequenceCardiaqueRepos; }
    public void setFrequenceCardiaqueRepos(int frequenceCardiaqueRepos) { this.frequenceCardiaqueRepos = frequenceCardiaqueRepos; }
    public int getQualiteSommeil() { return qualiteSommeil; }
    public void setQualiteSommeil(int qualiteSommeil) { this.qualiteSommeil = qualiteSommeil; }
    public int getNiveauFatigue() { return niveauFatigue; }
    public void setNiveauFatigue(int niveauFatigue) { this.niveauFatigue = niveauFatigue; }
    public double getChargeCumulee() { return chargeCumulee; }
    public void setChargeCumulee(double chargeCumulee) { this.chargeCumulee = chargeCumulee; }
    public int getScoreForme() { return scoreForme; }
    public void setScoreForme(int scoreForme) { this.scoreForme = scoreForme; }
    public StatutAptitude getStatutAptitude() { return statutAptitude; }
    public void setStatutAptitude(StatutAptitude statutAptitude) { this.statutAptitude = statutAptitude; }
    public String getRecommandationActuelle() { return recommandationActuelle; }
    public void setRecommandationActuelle(String recommandationActuelle) { this.recommandationActuelle = recommandationActuelle; }
    public List<BilanFormeJpaEntity> getBilans() { return bilans; }
    public void setBilans(List<BilanFormeJpaEntity> bilans) { this.bilans = bilans; }
    public List<RecommandationJpaEntity> getRecommandations() { return recommandations; }
    public void setRecommandations(List<RecommandationJpaEntity> recommandations) { this.recommandations = recommandations; }
}
