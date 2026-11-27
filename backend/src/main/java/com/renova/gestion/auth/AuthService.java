package com.renova.gestion.auth;

import com.renova.gestion.auth.dto.LoginRequest;
import com.renova.gestion.auth.dto.LoginResponse;
import com.renova.gestion.auth.dto.SessionUser;
import com.renova.gestion.audit.AuditService;
import com.renova.gestion.common.ApiException;
import com.renova.gestion.security.CurrentUser;
import com.renova.gestion.security.JwtService;
import com.renova.gestion.user.User;
import com.renova.gestion.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;
    private final CurrentUser currentUser;

    public AuthService(UserRepository repository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuditService auditService, CurrentUser currentUser) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
        this.currentUser = currentUser;
    }

    @Transactional
    public LoginResponse connecter(LoginRequest request) {
        User user = repository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect."));

        if (!passwordEncoder.matches(request.motDePasse(), user.getMotDePasse())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect.");
        }
        if (!user.isActif()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Ce compte est desactive. Contactez l'administrateur.");
        }

        user.setDerniereConnexion(Instant.now());
        repository.save(user);
        auditService.record("CONNEXION", "User", user.getId(), "Connexion reussie", user.getEmail());

        return new LoginResponse(jwtService.generate(user), jwtService.expiresInSeconds(), SessionUser.from(user));
    }

    @Transactional(readOnly = true)
    public SessionUser session() {
        return SessionUser.from(currentUser.require());
    }
}
