package com.sport.entrainement.training.interfaces.rest;

import com.sport.entrainement.training.application.service.ProgrammeApplicationService;
import com.sport.entrainement.training.interfaces.rest.dto.CreateProgrammeRequest;
import com.sport.entrainement.training.interfaces.rest.dto.ProgrammeResponse;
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
@RequestMapping("/api/training/programmes")
@Tag(name = "Programmes d'Entrainement", description = "Gestion des programmes personnalises par athlete")
public class ProgrammeController {

    private final ProgrammeApplicationService programmeService;

    public ProgrammeController(ProgrammeApplicationService programmeService) {
        this.programmeService = programmeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Creer un programme d'entrainement")
    public ProgrammeResponse creer(@Valid @RequestBody CreateProgrammeRequest request) {
        return ProgrammeResponse.fromDomain(programmeService.creerProgramme(
                request.athleteId(),
                request.titre(),
                request.objectif(),
                request.dateDebut(),
                request.dateFin()
        ));
    }

    @GetMapping
    @Operation(summary = "Lister les programmes d'entrainement (avec filtre optionnel par athleteId)")
    public List<ProgrammeResponse> lister(@RequestParam(required = false) String athleteId) {
        return programmeService.listerProgrammes(athleteId).stream()
                .map(ProgrammeResponse::fromDomain)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un programme d'entrainement par son identifiant")
    public ProgrammeResponse obtenir(@PathVariable UUID id) {
        return ProgrammeResponse.fromDomain(programmeService.obtenirProgramme(id));
    }

    @PostMapping("/{id}/terminer")
    @Operation(summary = "Marquer un programme d'entrainement comme TERMINE")
    public ProgrammeResponse terminer(@PathVariable UUID id) {
        return ProgrammeResponse.fromDomain(programmeService.terminerProgramme(id));
    }
}
