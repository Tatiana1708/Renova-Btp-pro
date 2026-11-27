package com.renova.gestion.user.dto;

import com.renova.gestion.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Le nom est obligatoire.")
        @Size(max = 150)
        String nom,

        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "Format d'email invalide.")
        @Size(max = 180)
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire.")
        @Size(min = 8, max = 100, message = "Le mot de passe doit contenir au moins 8 caracteres.")
        String motDePasse,

        @NotNull(message = "Le role est obligatoire.")
        Role role
) {
}
