package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.dto.ContratRequest;
import tn.esprit.autoloc.dto.ContratResponse;

public interface IContratService {

    ContratResponse create(ContratRequest request);

    ContratResponse findById(Long id);

    List<ContratResponse> findAll();

    ContratResponse update(Long id, ContratRequest request);

    void deleteById(Long id);

    ContratResponse affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    List<ContratResponse> findByClientNomAndPrenom(String nom, String prenom);

    List<ContratResponse> findContratsArrivantAEcheanceSousNHeures(int heures);
}