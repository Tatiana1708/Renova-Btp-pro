package com.renova.gestion.user.dto;

import com.renova.gestion.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank(message = "Le nom est obligatoire.")
        @Size(max = 150)
        String nom,

        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "Format d'email invalide.")
        @Size(max = 180)
        String email,

        @NotNull(message = "Le role est obligatoire.")
        Role role,

        boolean actif
) {
}
