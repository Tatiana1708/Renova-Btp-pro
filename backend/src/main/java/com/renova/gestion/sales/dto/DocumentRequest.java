package com.renova.gestion.sales.dto;

import com.renova.gestion.sales.DocumentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DocumentRequest(
        @NotNull(message = "Le type de document est obligatoire.")
        DocumentType type,

        Long partyId,

        LocalDate dateDocument,
        LocalDate dateEcheance,

        @DecimalMin(value = "0.00")
        @DecimalMax(value = "100.00")
        BigDecimal tauxTva,

        @DecimalMin(value = "0.00")
        @DecimalMax(value = "100.00")
        BigDecimal remiseGlobale,

        @Size(max = 300) String objet,
        @Size(max = 120) String referenceExterne,
        @Min(value = 0) @Max(value = 3650) Integer validiteJours,
        @Size(max = 120) String delaiEstimation,
        @Size(max = 255) String modalitesPaiement,
        @Size(max = 120) String modePaiement,
        @Size(max = 120) String referencePaiement,
        @Size(max = 255) String lieuLivraison,
        LocalDate dateSouhaitee,
        @Size(max = 500) String conditionsLivraison,

        @Size(max = 2000) String notes,
        @Size(max = 1000) String conditions,

        @Valid
        List<DocumentLineRequest> lignes
) {
}
