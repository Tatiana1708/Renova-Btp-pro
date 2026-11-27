package com.renova.gestion.sales.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record DocumentLineRequest(
        Long articleId,

        @Size(max = 200)
        String designation,

        @Size(max = 30)
        String unite,

        @NotNull(message = "La quantite est obligatoire.")
        @DecimalMin(value = "0.001", message = "La quantite doit etre superieure a zero.")
        BigDecimal quantite,

        @DecimalMin(value = "0.00", message = "Le prix ne peut pas etre negatif.")
        BigDecimal prixUnitaire,

        @DecimalMin(value = "0.00", message = "La remise ne peut pas etre negative.")
        @DecimalMax(value = "100.00", message = "La remise ne peut pas depasser 100%.")
        BigDecimal remise
) {
}
