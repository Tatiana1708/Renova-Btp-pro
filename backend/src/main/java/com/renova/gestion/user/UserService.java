package com.renova.gestion.user;

import com.renova.gestion.audit.AuditService;
import com.renova.gestion.common.ApiException;
import com.renova.gestion.common.PageResponse;
import com.renova.gestion.security.CurrentUser;
import com.renova.gestion.user.dto.CreateUserRequest;
import com.renova.gestion.user.dto.UpdateUserRequest;
import com.renova.gestion.user.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final CurrentUser currentUser;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder,
                       AuditService auditService, CurrentUser currentUser) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> lister(String recherche, int page, int taille) {
        String filtre = recherche == null || recherche.isBlank() ? "" : recherche.trim().toLowerCase();
        Page<User> resultat = repository.search(filtre, "%" + filtre + "%",
                PageRequest.of(page, Math.min(taille, 100)));
        return PageResponse.from(resultat, UserResponse::from);
    }

    @Transactional(readOnly = true)
    public UserResponse obtenir(Long id) {
        return UserResponse.from(require(id));
    }

    @Transactional
    public UserResponse creer(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Un compte utilise deja cet email.");
        }
        User user = new User();
        user.setNom(request.nom().trim());
        user.setEmail(email);
        user.setMotDePasse(passwordEncoder.encode(request.motDePasse()));
        user.setRole(request.role());
        user.setActif(true);
        repository.save(user);
        auditService.record("CREATION_UTILISATEUR", "User", user.getId(), "Compte " + email + " cree");
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse modifier(Long id, UpdateUserRequest request) {
        User user = require(id);
        String email = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw ApiException.conflict("Un compte utilise deja cet email.");
        }
        if (user.getId().equals(currentUser.require().getId()) && !request.actif()) {
            throw ApiException.badRequest("Vous ne pouvez pas desactiver votre propre compte.");
        }
        user.setNom(request.nom().trim());
        user.setEmail(email);
        user.setRole(request.role());
        user.setActif(request.actif());
        repository.save(user);
        auditService.record("MODIFICATION_UTILISATEUR", "User", id, "Compte " + email + " modifie");
        return UserResponse.from(user);
    }

    @Transactional
    public void reinitialiserMotDePasse(Long id, String motDePasse) {
        User user = require(id);
        user.setMotDePasse(passwordEncoder.encode(motDePasse));
        repository.save(user);
        auditService.record("REINITIALISATION_MOT_DE_PASSE", "User", id, "Mot de passe reinitialise");
    }

    public User require(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Utilisateur introuvable."));
    }
}
