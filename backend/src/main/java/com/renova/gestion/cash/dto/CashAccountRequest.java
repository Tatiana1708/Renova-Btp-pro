package com.renova.gestion.cash.dto;

import com.renova.gestion.cash.CashAccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CashAccountRequest(
        @NotBlank(message = "Le nom du compte est obligatoire.")
        @Size(max = 100)
        String nom,

        @NotNull(message = "Le type de compte est obligatoire.")
        CashAccountType type,

        @NotNull(message = "Le solde initial est obligatoire.")
        BigDecimal soldeInitial,

        boolean actif
) {
}
