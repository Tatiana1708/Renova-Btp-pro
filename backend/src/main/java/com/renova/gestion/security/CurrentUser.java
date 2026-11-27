package com.renova.gestion.security;

import com.renova.gestion.common.ApiException;
import com.renova.gestion.user.Role;
import com.renova.gestion.user.User;
import com.renova.gestion.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUser {

    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User require() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Session requise.");
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .filter(User::isActif)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Compte introuvable ou desactive."));
    }

    public String email() {
        return require().getEmail();
    }

    public boolean isAdmin() {
        return require().getRole() == Role.ADMIN;
    }
}
