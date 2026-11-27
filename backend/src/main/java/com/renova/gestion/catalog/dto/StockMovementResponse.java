package com.renova.gestion.catalog.dto;

import com.renova.gestion.catalog.StockMovement;
import com.renova.gestion.catalog.StockMovementType;

import java.math.BigDecimal;

public record StockMovementResponse(
        Long id,
        StockMovementType type,
        BigDecimal quantite,
        String motif,
        String date,
        String documentNumero,
        String utilisateurEmail
) {
    public static StockMovementResponse from(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getType(),
                movement.getQuantite(),
                movement.getMotif(),
                movement.getDateMouvement() == null ? null : movement.getDateMouvement().toString(),
                movement.getDocumentNumero(),
                movement.getUtilisateurEmail());
    }
}
