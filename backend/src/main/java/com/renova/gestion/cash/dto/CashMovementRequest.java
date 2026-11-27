package com.renova.gestion.cash.dto;

import com.renova.gestion.cash.CashMovementType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CashMovementRequest(
        @NotNull(message = "Le compte est obligatoire.")
        Long compteId,

        @NotNull(message = "Le sens du mouvement est obligatoire.")
        CashMovementType type,

        @NotNull(message = "Le montant est obligatoire.")
        @DecimalMin(value = "0.01", message = "Le montant doit etre superieur a zero.")
        BigDecimal montant,

        LocalDate date,

        @NotBlank(message = "La categorie est obligatoire.")
        @Size(max = 80)
        String categorie,

        @Size(max = 255)
        String motif,

        @Size(max = 80)
        String pieceReference
) {
}
