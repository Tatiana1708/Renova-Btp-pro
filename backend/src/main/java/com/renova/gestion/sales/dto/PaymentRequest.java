package com.renova.gestion.sales.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentRequest(
        @NotNull(message = "Le montant est obligatoire.")
        @DecimalMin(value = "0.01", message = "Le montant doit etre superieur a zero.")
        BigDecimal montant,

        @NotNull(message = "Le compte de tresorerie est obligatoire.")
        Long compteId,

        LocalDate date,

        @Size(max = 80)
        String modePaiement,

        @Size(max = 80)
        String reference
) {
}
