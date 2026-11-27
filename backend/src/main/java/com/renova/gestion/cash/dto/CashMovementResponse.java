package com.renova.gestion.cash.dto;

import com.renova.gestion.cash.CashMovement;

import java.math.BigDecimal;

public record CashMovementResponse(
        Long id,
        Long compteId,
        String compteNom,
        String type,
        String typeLibelle,
        BigDecimal montant,
        String date,
        String categorie,
        String motif,
        Long documentId,
        String documentNumero,
        String pieceReference,
        String utilisateurEmail
) {
    public static CashMovementResponse from(CashMovement movement) {
        return new CashMovementResponse(
                movement.getId(),
                movement.getAccount().getId(),
                movement.getAccount().getNom(),
                movement.getType().name(),
                movement.getType().getLibelle(),
                movement.getMontant(),
                movement.getDateMouvement() == null ? null : movement.getDateMouvement().toString(),
                movement.getCategorie(),
                movement.getMotif(),
                movement.getDocument() == null ? null : movement.getDocument().getId(),
                movement.getDocument() == null ? null : movement.getDocument().getNumero(),
                movement.getPieceReference(),
                movement.getUtilisateurEmail());
    }
}
