package com.renova.gestion.sales.dto;

import com.renova.gestion.sales.CommercialDocument;

import java.math.BigDecimal;
import java.util.List;

public record DocumentResponse(
        Long id,
        String type,
        String typeLibelle,
        String numero,
        String statut,
        String statutLibelle,
        Long partyId,
        String partyCode,
        String partyNom,
        String partyTelephone,
        String partyEmail,
        String partyAdresse,
        String dateDocument,
        String dateEcheance,
        BigDecimal tauxTva,
        BigDecimal remiseGlobale,
        BigDecimal totalHt,
        BigDecimal totalTva,
        BigDecimal totalTtc,
        BigDecimal montantPaye,
        BigDecimal resteAPayer,
        String objet,
        String referenceExterne,
        Integer validiteJours,
        String delaiEstimation,
        String modalitesPaiement,
        String modePaiement,
        String referencePaiement,
        String lieuLivraison,
        String dateSouhaitee,
        String conditionsLivraison,
        String notes,
        String conditions,
        String motifAnnulation,
        Long parentId,
        String parentNumero,
        String creePar,
        String emisLe,
        List<DocumentLineResponse> lignes
) {
    public static DocumentResponse from(CommercialDocument doc, BigDecimal montantPaye) {
        BigDecimal paye = montantPaye == null ? BigDecimal.ZERO : montantPaye;
        BigDecimal reste = doc.getTotalTtc().subtract(paye);
        if (reste.compareTo(BigDecimal.ZERO) < 0) {
            reste = BigDecimal.ZERO;
        }
        return new DocumentResponse(
                doc.getId(),
                doc.getType().name(),
                doc.getType().getLibelle(),
                doc.getNumero(),
                doc.getStatut().name(),
                doc.getStatut().getLibelle(),
                doc.getParty() == null ? null : doc.getParty().getId(),
                doc.getParty() == null ? null : doc.getParty().getCode(),
                doc.getParty() == null ? null : doc.getParty().getNom(),
                doc.getParty() == null ? null : doc.getParty().getTelephone(),
                doc.getParty() == null ? null : doc.getParty().getEmail(),
                doc.getParty() == null ? null : doc.getParty().getAdresse(),
                doc.getDateDocument() == null ? null : doc.getDateDocument().toString(),
                doc.getDateEcheance() == null ? null : doc.getDateEcheance().toString(),
                doc.getTauxTva(),
                doc.getRemiseGlobale(),
                doc.getTotalHt(),
                doc.getTotalTva(),
                doc.getTotalTtc(),
                paye,
                reste,
                doc.getObjet(),
                doc.getReferenceExterne(),
                doc.getValiditeJours(),
                doc.getDelaiEstimation(),
                doc.getModalitesPaiement(),
                doc.getModePaiement(),
                doc.getReferencePaiement(),
                doc.getLieuLivraison(),
                doc.getDateSouhaitee() == null ? null : doc.getDateSouhaitee().toString(),
                doc.getConditionsLivraison(),
                doc.getNotes(),
                doc.getConditions(),
                doc.getMotifAnnulation(),
                doc.getParent() == null ? null : doc.getParent().getId(),
                doc.getParent() == null ? null : doc.getParent().getNumero(),
                doc.getCreePar(),
                doc.getEmisLe() == null ? null : doc.getEmisLe().toString(),
                doc.getLignes().stream().map(DocumentLineResponse::from).toList());
    }
}
