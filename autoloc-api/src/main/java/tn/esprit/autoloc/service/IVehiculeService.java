package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.VehiculeRequest;
import tn.esprit.autoloc.dto.VehiculeResponse;

public interface IVehiculeService {

    VehiculeResponse create(VehiculeRequest request);

    VehiculeResponse findById(Long id);

    List<VehiculeResponse> findAll();

    VehiculeResponse update(Long id, VehiculeRequest request);

    void deleteById(Long id);

    VehiculeResponse affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    VehiculeResponse affecterMaintenanceAvehicule(String description, String immatriculation);

    List<VehiculeResponse> findVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin);
}