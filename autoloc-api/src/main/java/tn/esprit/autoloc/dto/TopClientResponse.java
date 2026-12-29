package tn.esprit.autoloc.dto;

public record TopClientResponse(
        Long idClient,
        String nom,
        String prenom,
        String email,
        Long nombreReservations) {
}
