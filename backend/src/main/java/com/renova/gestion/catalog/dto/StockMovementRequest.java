package com.renova.gestion.catalog.dto;

import com.renova.gestion.catalog.StockMovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StockMovementRequest(
        @NotNull(message = "Le type de mouvement est obligatoire.")
        StockMovementType type,

        @NotNull(message = "La quantite est obligatoire.")
        BigDecimal quantite,

        @Size(max = 255)
        String motif,

        LocalDate date
) {
}
