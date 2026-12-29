package tn.esprit.autoloc.web;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class Atelier9QueriesAndEndpointsTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private IAgenceRepository agenceRepository;
    @Autowired
    private IVehiculeRepository vehiculeRepository;
    @Autowired
    private IClientRepository clientRepository;
    @Autowired
    private IReservationRepository reservationRepository;
    @Autowired
    private IContratRepository contratRepository;

    private MockMvc mockMvc;

    private Agence agenceTunis;
    private Agence agenceSfax;
    private Vehicule suvLibre;
    private Vehicule suvReserve;
    private Vehicule suvMaintenance;
    private Client client1;
    private Client client2;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        agenceTunis = saveAgence("AutoLoc Tunis", "Tunis");
        agenceSfax = saveAgence("AutoLoc Sfax", "Sfax");

        suvLibre = saveVehicule("100-TU-1000", "Hyundai", "Tucson", CategorieVehicule.SUV,
                new BigDecimal("180.00"), StatutVehicule.DISPONIBLE, agenceTunis);
        suvReserve = saveVehicule("200-TU-2000", "Kia", "Sportage", CategorieVehicule.SUV,
                new BigDecimal("190.00"), StatutVehicule.DISPONIBLE, agenceTunis);
        suvMaintenance = saveVehicule("300-TU-3000", "Nissan", "Qashqai", CategorieVehicule.SUV,
                new BigDecimal("170.00"), StatutVehicule.MAINTENANCE, agenceTunis);
        Vehicule citadineSfax = saveVehicule("400-TU-4000", "Renault", "Clio", CategorieVehicule.CITADINE,
                new BigDecimal("95.00"), StatutVehicule.DISPONIBLE, agenceSfax);

        client1 = saveClient("Ben Ali", "Sami", "sami@autoloc.tn", "PERM-001");
        client2 = saveClient("Trabelsi", "Amira", "amira@autoloc.tn", "PERM-002");
        Client client3 = saveClient("Gharbi", "Youssef", "youssef@autoloc.tn", "PERM-003");
        Client client4 = saveClient("Mansouri", "Nour", "nour@autoloc.tn", "PERM-004");
        Client client5 = saveClient("Jaziri", "Karim", "karim@autoloc.tn", "PERM-005");
        Client client6 = saveClient("Khelifi", "Ines", "ines@autoloc.tn", "PERM-006");

        LocalDate today = LocalDate.now();

        // Client1 : 3 réservations sur suvLibre (dont 1 annulée pour tester le filtre chevauchement)
        Reservation r1 = saveReservation(today.plusDays(1), today.plusDays(2),
                StatutReservation.CONFIRMEE, suvReserve, client1);
        saveContrat(today.minusDays(1), new BigDecimal("550.00"), true, r1);

        Reservation r2 = saveReservation(today.plusDays(10), today.plusDays(12),
                StatutReservation.CONFIRMEE, suvLibre, client1);
        saveContrat(today, new BigDecimal("300.00"), true, r2);

        // Réservation expirant hors fenêtre 48h (dans 5 jours)
        Reservation r3 = saveReservation(today.plusDays(3), today.plusDays(5),
                StatutReservation.CONFIRMEE, suvLibre, client1);
        saveContrat(today, new BigDecimal("250.00"), true, r3);

        // Réservation annulée sur suvLibre pendant today+1..today+2 -> ne doit PAS bloquer suvLibre
        saveReservation(today.plusDays(1), today.plusDays(2),
                StatutReservation.ANNULEE, suvLibre, client2);

        // Réservations supplémentaires pour tester le top 5 clients :
        // client1=3, client2=4, client3=2, client4=1, client5=5, client6=0 (ou inversement)
        saveReservation(today.plusDays(20), today.plusDays(21), StatutReservation.CONFIRMEE, citadineSfax, client2);
        saveReservation(today.plusDays(22), today.plusDays(23), StatutReservation.CONFIRMEE, citadineSfax, client2);
        saveReservation(today.plusDays(24), today.plusDays(25), StatutReservation.CONFIRMEE, citadineSfax, client2);

        saveReservation(today.plusDays(30), today.plusDays(31), StatutReservation.CONFIRMEE, citadineSfax, client3);
        saveReservation(today.plusDays(32), today.plusDays(33), StatutReservation.CONFIRMEE, citadineSfax, client3);

        saveReservation(today.plusDays(40), today.plusDays(41), StatutReservation.CONFIRMEE, citadineSfax, client4);

        for (int i = 0; i < 5; i++) {
            saveReservation(today.plusDays(50 + i * 2L), today.plusDays(51 + i * 2L),
                    StatutReservation.CONFIRMEE, citadineSfax, client5);
        }
        // client6 a 0 réservation -> doit être exclu du top 5
        // Agence Sfax a un contrat de 200.00
        Reservation rSfax = saveReservation(today.plusDays(65), today.plusDays(66),
                StatutReservation.CONFIRMEE, citadineSfax, client6);
        saveContrat(today, new BigDecimal("200.00"), true, rSfax);
    }

    @Test
    void keyword_contratsParNomEtPrenomClient() throws Exception {
        mockMvc.perform(get("/contrats/client")
                        .param("nom", "Ben Ali")
                        .param("prenom", "Sami"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void keyword_reservationsClientVehiculeDateFinBetweenOrderDesc() throws Exception {
        LocalDate today = LocalDate.now();
        mockMvc.perform(get("/reservations/recherche")
                        .param("idClient", client1.getIdClient().toString())
                        .param("idVehicule", suvLibre.getIdVehicule().toString())
                        .param("dateDebut", today.plusDays(4).toString())
                        .param("dateFin", today.plusDays(15).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].dateFin", is(today.plusDays(12).toString())))
                .andExpect(jsonPath("$[1].dateFin", is(today.plusDays(5).toString())));
    }

    @Test
    void keyword_agencesAvecContratSuperieurAMontant() throws Exception {
        mockMvc.perform(get("/agences/contrats-superieurs")
                        .param("montant", "400"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom", is("AutoLoc Tunis")));
    }

    @Test
    void jpql_vehiculesDisponiblesExclutChevauchementEtMaintenance() throws Exception {
        LocalDate today = LocalDate.now();
        mockMvc.perform(get("/vehicules/disponibles")
                        .param("ville", "tunis")
                        .param("categorie", "SUV")
                        .param("dateDebut", today.plusDays(1).toString())
                        .param("dateFin", today.plusDays(2).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].immatriculation", is("100-TU-1000")));
    }

    @Test
    void jpql_chiffreAffairesParAgence() throws Exception {
        mockMvc.perform(get("/agences/chiffre-affaires"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nomAgence", is("AutoLoc Tunis")))
                .andExpect(jsonPath("$[0].chiffreAffaires", is(1100.0)))
                .andExpect(jsonPath("$[1].nomAgence", is("AutoLoc Sfax")))
                .andExpect(jsonPath("$[1].chiffreAffaires", is(200.0)));
    }

    @Test
    void jpql_contratsArrivantAEcheanceSousNHeures() throws Exception {
        mockMvc.perform(get("/contrats/echeance")
                        .param("heures", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].montantTotal", is(550.0)));
    }

    @Test
    void jpql_top5ClientsParNombreReservations() throws Exception {
        mockMvc.perform(get("/clients/top5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].nom", is("Jaziri")))
                .andExpect(jsonPath("$[0].nombreReservations", is(5)))
                .andExpect(jsonPath("$[1].nom", is("Trabelsi")))
                .andExpect(jsonPath("$[1].nombreReservations", is(4)))
                .andExpect(jsonPath("$[2].nom", is("Ben Ali")))
                .andExpect(jsonPath("$[2].nombreReservations", is(3)));
    }

    private Agence saveAgence(String nom, String ville) {
        Agence agence = new Agence();
        agence.setNom(nom);
        agence.setVille(ville);
        agence.setAdresse("Avenue Habib Bourguiba");
        agence.setTelephone("71000000");
        return agenceRepository.save(agence);
    }

    private Vehicule saveVehicule(String immat, String marque, String modele, CategorieVehicule cat,
                                  BigDecimal tarif, StatutVehicule statut, Agence agence) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immat);
        v.setMarque(marque);
        v.setModele(modele);
        v.setCategorie(cat);
        v.setTarifJournalier(tarif);
        v.setStatut(statut);
        v.setAgence(agence);
        return vehiculeRepository.save(v);
    }

    private Client saveClient(String nom, String prenom, String email, String permis) {
        Client c = new Client();
        c.setNom(nom);
        c.setPrenom(prenom);
        c.setEmail(email);
        c.setTelephone("22000000");
        c.setNumPermis(permis);
        c.setDateInscription(LocalDate.now());
        return clientRepository.save(c);
    }

    private Reservation saveReservation(LocalDate debut, LocalDate fin, StatutReservation statut,
                                        Vehicule vehicule, Client client) {
        Reservation r = new Reservation();
        r.setDateDebut(debut);
        r.setDateFin(fin);
        r.setStatut(statut);
        r.setVehicule(vehicule);
        r.setClient(client);
        return reservationRepository.save(r);
    }

    private Contrat saveContrat(LocalDate signature, BigDecimal montant, boolean valide, Reservation r) {
        Contrat c = new Contrat();
        c.setDateSignature(signature);
        c.setMontantTotal(montant);
        c.setValide(valide);
        c.setReservation(r);
        r.setContrat(c);
        return contratRepository.save(c);
    }
}
