package com.renova.gestion.dashboard.dto;

import com.renova.gestion.cash.dto.CashAccountResponse;
import com.renova.gestion.catalog.dto.ArticleResponse;
import com.renova.gestion.sales.dto.DocumentSummary;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        Indicateurs indicateurs,
        List<PointVente> ventesParMois,
        List<ArticleResponse> alertes,
        List<DocumentSummary> documentsRecents,
        List<CashAccountResponse> comptes
) {

    public record Indicateurs(
            BigDecimal chiffreAffairesMois,
            BigDecimal chiffreAffairesAnnee,
            BigDecimal encoursClients,
            BigDecimal soldeTresorerie,
            BigDecimal recettesMois,
            BigDecimal depensesMois,
            long articlesEnAlerte,
            long clientsActifs,
            long facturesMois,
            long devisEnAttente
    ) {
    }

    public record PointVente(String mois, String libelle, BigDecimal montant) {
    }
}
