package tn.esprit.autoloc.dto;

import java.math.BigDecimal;

public record ChiffreAffairesAgenceResponse(
        Long idAgence,
        String nomAgence,
        String ville,
        BigDecimal chiffreAffaires) {

    public ChiffreAffairesAgenceResponse {
        chiffreAffaires = chiffreAffaires != null ? chiffreAffaires : BigDecimal.ZERO;
    }
}
