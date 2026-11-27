package com.renova.gestion.sales.dto;

import com.renova.gestion.sales.DocumentLine;

import java.math.BigDecimal;

public record DocumentLineResponse(
        Long id,
        Long articleId,
        String articleReference,
        String designation,
        String unite,
        BigDecimal quantite,
        BigDecimal prixUnitaire,
        BigDecimal remise,
        BigDecimal totalLigne
) {
    public static DocumentLineResponse from(DocumentLine line) {
        return new DocumentLineResponse(
                line.getId(),
                line.getArticle() == null ? null : line.getArticle().getId(),
                line.getArticle() == null ? null : line.getArticle().getReference(),
                line.getDesignation(),
                line.getUnite() != null ? line.getUnite()
                        : line.getArticle() == null ? null : line.getArticle().getUnite(),
                line.getQuantite(),
                line.getPrixUnitaire(),
                line.getRemise(),
                line.getTotalLigne());
    }
}
