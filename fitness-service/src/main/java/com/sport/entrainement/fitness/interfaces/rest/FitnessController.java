package com.sport.entrainement.fitness.interfaces.rest;

import com.sport.entrainement.fitness.application.service.FitnessApplicationService;
import com.sport.entrainement.fitness.interfaces.rest.dto.AptitudeResponse;
import com.sport.entrainement.fitness.interfaces.rest.dto.CreateProfilRequest;
import com.sport.entrainement.fitness.interfaces.rest.dto.EnregistrerBilanRequest;
import com.sport.entrainement.fitness.interfaces.rest.dto.EnregistrerRecuperationRequest;
import com.sport.entrainement.fitness.interfaces.rest.dto.ProfilFormeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/fitness/profils")
@Tag(name = "Mise en Forme & Recuperation", description = "Gestion des profils physiques, bilans, aptitude et recuperation")
public class FitnessController {

    private final FitnessApplicationService fitnessService;

    public FitnessController(FitnessApplicationService fitnessService) {
        this.fitnessService = fitnessService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Creer un profil de mise en forme pour un athlete")
    public ProfilFormeResponse creer(@Valid @RequestBody CreateProfilRequest request) {
        return ProfilFormeResponse.fromDomain(fitnessService.creerProfil(
                request.athleteId(),
                request.nomAthlete(),
                request.poidsKg(),
                request.tailleCm(),
                request.frequenceCardiaqueRepos(),
                request.qualiteSommeil(),
                request.niveauFatigue()
        ));
    }

    @GetMapping
    @Operation(summary = "Lister tous les profils de mise en forme")
    public List<ProfilFormeResponse> lister() {
        return fitnessService.listerProfils().stream()
                .map(ProfilFormeResponse::fromDomain)
                .toList();
    }

    @GetMapping("/{athleteId}")
    @Operation(summary = "Consulter le profil complet de mise en forme d'un athlete")
    public ProfilFormeResponse obtenir(@PathVariable String athleteId) {
        return ProfilFormeResponse.fromDomain(fitnessService.obtenirProfil(athleteId));
    }

    @GetMapping("/{athleteId}/aptitude")
    @Operation(summary = "Consulter l'aptitude physique (utilise aussi en synchrone par training-service)")
    public AptitudeResponse verifierAptitude(@PathVariable String athleteId) {
        return AptitudeResponse.fromDomain(fitnessService.obtenirProfil(athleteId));
    }

    @PostMapping("/{athleteId}/bilans")
    @Operation(summary = "Enregistrer un nouveau bilan physiologique et recalculer le score de forme")
    public ProfilFormeResponse enregistrerBilan(
            @PathVariable String athleteId,
            @Valid @RequestBody EnregistrerBilanRequest request
    ) {
        return ProfilFormeResponse.fromDomain(fitnessService.enregistrerBilan(
                athleteId,
                request.poidsKg(),
                request.frequenceCardiaqueRepos(),
                request.qualiteSommeil(),
                request.niveauFatigue()
        ));
    }

    @PostMapping("/{athleteId}/recuperation")
    @Operation(summary = "Enregistrer une periode de recuperation pour diminuer la fatigue et la charge cumulee")
    public ProfilFormeResponse enregistrerRecuperation(
            @PathVariable String athleteId,
            @Valid @RequestBody EnregistrerRecuperationRequest request
    ) {
        return ProfilFormeResponse.fromDomain(fitnessService.enregistrerRecuperation(
                athleteId,
                request.joursRepos()
        ));
    }
}
