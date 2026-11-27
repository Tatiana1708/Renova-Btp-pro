package com.renova.gestion.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnnulationRequest(
        @NotBlank(message = "Le motif d'annulation est obligatoire.")
        @Size(max = 500)
        String motif
) {
}
