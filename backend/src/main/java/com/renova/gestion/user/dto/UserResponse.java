package com.renova.gestion.user.dto;

import com.renova.gestion.user.Role;
import com.renova.gestion.user.User;

public record UserResponse(
        Long id,
        String nom,
        String email,
        Role role,
        boolean actif,
        String derniereConnexion,
        String creeLe
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getNom(),
                user.getEmail(),
                user.getRole(),
                user.isActif(),
                user.getDerniereConnexion() == null ? null : user.getDerniereConnexion().toString(),
                user.getCreeLe() == null ? null : user.getCreeLe().toString());
    }
}
