package com.renova.gestion.catalog.dto;

import com.renova.gestion.catalog.Article;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ArticleRequest(
        @NotBlank(message = "La reference est obligatoire.")
        @Size(max = 60)
        String reference,

        @NotBlank(message = "La designation est obligatoire.")
        @Size(max = 200)
        String designation,

        @NotBlank(message = "L'unite est obligatoire.")
        @Size(max = 30)
        String unite,

        @Size(max = 80) String categorie,

        @NotNull(message = "Le prix unitaire est obligatoire.")
        @DecimalMin(value = "0.00", message = "Le prix ne peut pas etre negatif.")
        BigDecimal prixUnitaire,

        @DecimalMin(value = "0.00", message = "Le prix d'achat ne peut pas etre negatif.")
        BigDecimal prixAchat,

        @NotNull(message = "Le seuil de stock est obligatoire.")
        @DecimalMin(value = "0.000", message = "Le seuil ne peut pas etre negatif.")
        BigDecimal seuilStock,

        boolean actif
) {
    public static ArticleRequest from(Article article) {
        return new ArticleRequest(
                article.getReference(),
                article.getDesignation(),
                article.getUnite(),
                article.getCategorie(),
                article.getPrixUnitaire(),
                article.getPrixAchat(),
                article.getSeuilStock(),
                article.isActif());
    }
}
