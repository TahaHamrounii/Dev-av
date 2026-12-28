package com.sport.fitness.service;

import com.sport.fitness.domain.ProfilForme;
import com.sport.fitness.repository.ProfilFormeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfilFormeService {

    private final ProfilFormeRepository repository;

    public ProfilFormeService(ProfilFormeRepository repository) {
        this.repository = repository;
    }

    public ProfilForme creer(String athleteId, String nom, double poidsKg, double tailleCm, int fatigue) {
        ProfilForme profil = new ProfilForme(athleteId, nom, poidsKg, tailleCm, fatigue);
        return repository.save(profil);
    }

    public List<ProfilForme> lister() {
        return repository.findAll();
    }

    public ProfilForme obtenir(String athleteId) {
        return repository.findById(athleteId)
                .orElseThrow(() -> new IllegalArgumentException("Profil introuvable : " + athleteId));
    }

    public ProfilForme ajusterFatigue(String athleteId, int delta) {
        ProfilForme profil = obtenir(athleteId);
        profil.ajusterFatigue(delta);
        return repository.save(profil);
    }

    public ProfilForme reposer(String athleteId) {
        ProfilForme profil = obtenir(athleteId);
        profil.reposer();
        return repository.save(profil);
    }
}
