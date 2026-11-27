package com.renova.gestion.settings.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CompanySettingsRequest(
        @NotBlank(message = "La raison sociale est obligatoire.")
        @Size(max = 180)
        String nomSociete,

        @Size(max = 200) String slogan,
        @Size(max = 255) String specialites,
        @Size(max = 40) String whatsapp,
        @Size(max = 40) String appel,

        @Size(max = 700000, message = "Le logo est trop volumineux (700 Ko maximum).")
        String logoData,

        @Size(max = 255) String adresse,
        @Size(max = 100) String ville,
        @Size(max = 100) String pays,
        @Size(max = 60) String telephone,

        @Email(message = "Format d'email invalide.")
        @Size(max = 180)
        String email,

        @Size(max = 60) String numeroContribuable,

        @NotBlank(message = "La devise est obligatoire.")
        @Size(max = 10)
        String devise,

        @NotNull(message = "Le taux de TVA est obligatoire.")
        @DecimalMin(value = "0.00", message = "Le taux de TVA ne peut pas etre negatif.")
        @DecimalMax(value = "100.00", message = "Le taux de TVA ne peut pas depasser 100.")
        BigDecimal tauxTva,

        @Size(max = 1500) String mentionsLegales,
        @Size(max = 500) String conditionsPaiement,
        boolean autoriserStockNegatif
) {
}
