package com.sport.entrainement.training.interfaces.rest;

import com.sport.entrainement.training.application.service.SeanceApplicationService;
import com.sport.entrainement.training.domain.model.Exercice;
import com.sport.entrainement.training.interfaces.rest.dto.CreateSeanceRequest;
import com.sport.entrainement.training.interfaces.rest.dto.ExerciceRequest;
import com.sport.entrainement.training.interfaces.rest.dto.SeanceResponse;
import com.sport.entrainement.training.interfaces.rest.dto.TerminerSeanceRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/training/seances")
@Tag(name = "Seances d'Entrainement", description = "Planification, execution et cloture des seances d'entrainement")
public class SeanceController {

    private final SeanceApplicationService seanceService;

    public SeanceController(SeanceApplicationService seanceService) {
        this.seanceService = seanceService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Planifier une seance (verifie l'aptitude de l'athlete aupres de fitness-service)")
    public SeanceResponse planifier(@Valid @RequestBody CreateSeanceRequest request) {
        List<Exercice> exercices = request.exercices() == null ? List.of() : request.exercices().stream()
                .map(e -> new Exercice(UUID.randomUUID(), e.nom(), e.series(), e.repetitions(), e.poidsKg()))
                .toList();

        var result = seanceService.planifierSeance(
                request.athleteId(),
                request.programmeId(),
                request.titre(),
                request.type(),
                request.datePlanifiee(),
                request.dureeMinutes(),
                request.intensiteRpe(),
                exercices
        );
        return SeanceResponse.fromDomain(result.seance(), result.aptitudeVerifiee());
    }

    @GetMapping
    @Operation(summary = "Lister les seances (filtres optionnels par athleteId ou programmeId)")
    public List<SeanceResponse> lister(
            @RequestParam(required = false) String athleteId,
            @RequestParam(required = false) UUID programmeId
    ) {
        return seanceService.listerSeances(athleteId, programmeId).stream()
                .map(SeanceResponse::fromDomain)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter le detail d'une seance d'entrainement")
    public SeanceResponse obtenir(@PathVariable UUID id) {
        return SeanceResponse.fromDomain(seanceService.obtenirSeance(id));
    }

    @PostMapping("/{id}/exercices")
    @Operation(summary = "Ajouter un exercice a une seance planifiee ou en cours")
    public SeanceResponse ajouterExercice(@PathVariable UUID id, @Valid @RequestBody ExerciceRequest request) {
        Exercice exercice = new Exercice(UUID.randomUUID(), request.nom(), request.series(), request.repetitions(), request.poidsKg());
        return SeanceResponse.fromDomain(seanceService.ajouterExercice(id, exercice));
    }

    @PostMapping("/{id}/demarrer")
    @Operation(summary = "Demarrer une seance planifiee (PLANIFIEE -> EN_COURS)")
    public SeanceResponse demarrer(@PathVariable UUID id) {
        return SeanceResponse.fromDomain(seanceService.demarrerSeance(id));
    }

    @PostMapping("/{id}/terminer")
    @Operation(summary = "Terminer une seance, calculer la charge (Strategy) et publier SeanceTermineeEvent sur RabbitMQ")
    public SeanceResponse terminer(@PathVariable UUID id, @Valid @RequestBody(required = false) TerminerSeanceRequest request) {
        Integer duree = request != null ? request.dureeReelleMinutes() : null;
        Integer intensite = request != null ? request.intensiteReelleRpe() : null;
        return SeanceResponse.fromDomain(seanceService.terminerSeance(id, duree, intensite));
    }

    @PostMapping("/{id}/annuler")
    @Operation(summary = "Annuler une seance non terminee")
    public SeanceResponse annuler(@PathVariable UUID id) {
        return SeanceResponse.fromDomain(seanceService.annulerSeance(id));
    }
}
