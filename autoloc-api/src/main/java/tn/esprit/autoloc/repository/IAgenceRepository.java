package tn.esprit.autoloc.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.dto.ChiffreAffairesAgenceResponse;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // Keyword : liste des agences ayant un contrat dont le montant total dépasse le seuil donné
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    // JPQL : chiffre d'affaires (somme des montants de contrats) par agence
    @Query("""
            SELECT new tn.esprit.autoloc.dto.ChiffreAffairesAgenceResponse(
                a.idAgence,
                a.nom,
                a.ville,
                SUM(c.montantTotal)
            )
            FROM Agence a
            LEFT JOIN a.vehicules v
            LEFT JOIN v.reservations r
            LEFT JOIN r.contrat c
            GROUP BY a.idAgence, a.nom, a.ville
            ORDER BY COALESCE(SUM(c.montantTotal), 0) DESC, a.idAgence ASC
            """)
    List<ChiffreAffairesAgenceResponse> calculerChiffreAffairesParAgence();
}