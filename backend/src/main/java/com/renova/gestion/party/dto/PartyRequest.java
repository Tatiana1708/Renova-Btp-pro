package com.renova.gestion.party.dto;

import com.renova.gestion.party.PartyType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PartyRequest(
        @Size(max = 40)
        @Pattern(regexp = "^$|^[A-Za-z0-9\\-_. ]{2,40}$", message = "Code invalide (2 a 40 caracteres).")
        String code,

        @NotNull(message = "Le type est obligatoire.")
        PartyType type,

        @NotBlank(message = "Le nom ou la raison sociale est obligatoire.")
        @Size(max = 180)
        String nom,

        @Size(max = 150) String personneContact,

        @Email(message = "Format d'email invalide.")
        @Size(max = 180)
        String email,

        @Size(max = 40) String telephone,
        @Size(max = 255) String adresse,
        @Size(max = 100) String ville,
        @Size(max = 100) String pays,
        @Size(max = 60) String numeroContribuable,
        @Size(max = 1000) String notes,
        boolean actif
) {
}
