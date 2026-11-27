package com.renova.gestion.catalog.dto;

import com.renova.gestion.catalog.Article;

import java.math.BigDecimal;

public record ArticleResponse(
        Long id,
        String reference,
        String designation,
        String unite,
        String categorie,
        BigDecimal prixUnitaire,
        BigDecimal prixAchat,
        BigDecimal seuilStock,
        BigDecimal quantiteStock,
        boolean enAlerte,
        boolean actif
) {
    public static ArticleResponse from(Article article, BigDecimal quantiteStock) {
        boolean alerte = quantiteStock.compareTo(article.getSeuilStock()) <= 0;
        return new ArticleResponse(
                article.getId(),
                article.getReference(),
                article.getDesignation(),
                article.getUnite(),
                article.getCategorie(),
                article.getPrixUnitaire(),
                article.getPrixAchat(),
                article.getSeuilStock(),
                quantiteStock,
                alerte,
                article.isActif());
    }
}
