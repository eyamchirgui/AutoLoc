package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.dto.ContratRequest;
import tn.esprit.autoloc.dto.ContratResponse;
import tn.esprit.autoloc.service.IContratService;

@Tag(name = "Contrats", description = "Gestion des contrats de location")
@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    @Operation(summary = "Créer un contrat")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratResponse create(@Valid @RequestBody ContratRequest request) {
        return contratService.create(request);
    }

    @Operation(summary = "Affecter un contrat à une réservation")
    @PostMapping("/affecter")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratResponse affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @Operation(summary = "Consulter un contrat par identifiant")
    @GetMapping("/{id}")
    public ContratResponse findById(@PathVariable Long id) {
        return contratService.findById(id);
    }

    @Operation(summary = "Lister tous les contrats")
    @GetMapping
    public List<ContratResponse> findAll() {
        return contratService.findAll();
    }

    @Operation(summary = "Lister les contrats d'un client par nom et prénom",
            description = "Requête keyword Spring Data JPA sur les contrats associés à un client.")
    @ApiResponse(responseCode = "200", description = "Liste des contrats du client")
    @ApiResponse(responseCode = "400", description = "Nom ou prénom manquant")
    @GetMapping("/client")
    public List<ContratResponse> findByClientNomAndPrenom(
            @RequestParam String nom,
            @RequestParam String prenom) {
        return contratService.findByClientNomAndPrenom(nom, prenom);
    }

    @Operation(summary = "Lister les contrats arrivant à échéance sous N heures",
            description = "Requête JPQL retournant les contrats valides dont la réservation active arrive à échéance sous N heures.")
    @ApiResponse(responseCode = "200", description = "Liste des contrats proches de l'échéance")
    @ApiResponse(responseCode = "400", description = "Nombre d'heures négatif")
    @GetMapping("/echeance")
    public List<ContratResponse> findContratsArrivantAEcheanceSousNHeures(
            @RequestParam(defaultValue = "48") int heures) {
        return contratService.findContratsArrivantAEcheanceSousNHeures(heures);
    }

    @Operation(summary = "Modifier un contrat")
    @PutMapping("/{id}")
    public ContratResponse update(@PathVariable Long id, @Valid @RequestBody ContratRequest request) {
        return contratService.update(id, request);
    }

    @Operation(summary = "Supprimer un contrat")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }
}