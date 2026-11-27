package com.renova.gestion.sales.dto;

import com.renova.gestion.sales.CommercialDocument;

import java.math.BigDecimal;

public record DocumentSummary(
        Long id,
        String type,
        String typeLibelle,
        String numero,
        String statut,
        String statutLibelle,
        Long partyId,
        String partyNom,
        String dateDocument,
        String dateEcheance,
        BigDecimal totalTtc,
        BigDecimal montantPaye,
        BigDecimal resteAPayer
) {
    public static DocumentSummary from(CommercialDocument doc, BigDecimal montantPaye) {
        BigDecimal paye = montantPaye == null ? BigDecimal.ZERO : montantPaye;
        BigDecimal reste = doc.getTotalTtc().subtract(paye);
        if (reste.compareTo(BigDecimal.ZERO) < 0) {
            reste = BigDecimal.ZERO;
        }
        return new DocumentSummary(
                doc.getId(),
                doc.getType().name(),
                doc.getType().getLibelle(),
                doc.getNumero(),
                doc.getStatut().name(),
                doc.getStatut().getLibelle(),
                doc.getParty() == null ? null : doc.getParty().getId(),
                doc.getParty() == null ? null : doc.getParty().getNom(),
                doc.getDateDocument() == null ? null : doc.getDateDocument().toString(),
                doc.getDateEcheance() == null ? null : doc.getDateEcheance().toString(),
                doc.getTotalTtc(),
                paye,
                reste);
    }
}
