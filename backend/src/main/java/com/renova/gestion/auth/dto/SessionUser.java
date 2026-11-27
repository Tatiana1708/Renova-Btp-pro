package com.renova.gestion.auth.dto;

import com.renova.gestion.user.Role;
import com.renova.gestion.user.User;

public record SessionUser(
        Long id,
        String nom,
        String email,
        Role role
) {
    public static SessionUser from(User user) {
        return new SessionUser(user.getId(), user.getNom(), user.getEmail(), user.getRole());
    }
}
