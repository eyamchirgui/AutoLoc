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
import tn.esprit.autoloc.dto.ReservationRequest;
import tn.esprit.autoloc.dto.ReservationResponse;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.service.IReservationService;

@Tag(name = "Réservations", description = "Gestion des réservations")
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;

    @Operation(summary = "Créer une réservation")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@Valid @RequestBody ReservationRequest request) {
        return reservationService.create(request);
    }

    @Operation(summary = "Créer une réservation et son contrat associé")
    @PostMapping("/with-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return reservationService.creerReservationEtContratAssocie(requestDTO);
    }

    @Operation(summary = "Consulter une réservation par identifiant")
    @GetMapping("/{id}")
    public ReservationResponse findById(@PathVariable Long id) {
        return reservationService.findById(id);
    }

    @Operation(summary = "Lister toutes les réservations")
    @GetMapping
    public List<ReservationResponse> findAll() {
        return reservationService.findAll();
    }

    @Operation(summary = "Rechercher les réservations d'un client pour un véhicule par date de fin",
            description = "Requête keyword retournant les réservations d'un client pour un véhicule dont la date de fin est comprise entre deux dates, triées par date de fin décroissante.")
    @ApiResponse(responseCode = "200", description = "Liste des réservations correspondantes")
    @ApiResponse(responseCode = "400", description = "Paramètres ou plage de dates invalides")
    @GetMapping("/recherche")
    public List<ReservationResponse> findByClientAndVehiculeAndDateFinBetween(
            @RequestParam Long idClient,
            @RequestParam Long idVehicule,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return reservationService.findByClientAndVehiculeAndDateFinBetween(
                idClient, idVehicule, dateDebut, dateFin);
    }

    @Operation(summary = "Modifier une réservation")
    @PutMapping("/{id}")
    public ReservationResponse update(@PathVariable Long id, @Valid @RequestBody ReservationRequest request) {
        return reservationService.update(id, request);
    }

    @Operation(summary = "Affecter une réservation à un client par nom et prénom")
    @PutMapping("/{idReservation}/client")
    public ReservationResponse affecterReservationAClient(
            @PathVariable Long idReservation,
            @RequestParam String nom,
            @RequestParam String prenom) {
        return reservationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    @Operation(summary = "Supprimer une réservation")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        reservationService.deleteById(id);
    }
}