package tn.esprit.autoloc.repository;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.TopClientResponse;

public interface IClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByNomAndPrenom(String nom, String prenom);

    // JPQL : top clients par nombre de réservations
    @Query("""
            SELECT new tn.esprit.autoloc.dto.TopClientResponse(
                c.idClient,
                c.nom,
                c.prenom,
                c.email,
                COUNT(r)
            )
            FROM Client c
            LEFT JOIN c.reservations r
            GROUP BY c.idClient, c.nom, c.prenom, c.email
            ORDER BY COUNT(r) DESC, c.idClient ASC
            """)
    List<TopClientResponse> findTopClientsByReservationCount(Pageable pageable);
}