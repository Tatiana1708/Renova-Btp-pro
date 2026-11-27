package com.renova.gestion.auth.dto;

public record LoginResponse(
        String token,
        long expiresIn,
        SessionUser utilisateur
) {
}
