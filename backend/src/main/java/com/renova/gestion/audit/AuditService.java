package com.renova.gestion.audit;

import com.renova.gestion.security.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final AuditLogRepository repository;
    private final CurrentUser currentUser;

    public AuditService(AuditLogRepository repository, CurrentUser currentUser) {
        this.repository = repository;
        this.currentUser = currentUser;
    }

    public void record(String action, String entite, Object entiteId, String details) {
        record(action, entite, entiteId, details, null);
    }

    /**
     * Enregistre une action tracee. L'email est explicite pour les operations
     * realisees avant l'ouverture de session (connexion par exemple).
     */
    public void record(String action, String entite, Object entiteId, String details, String email) {
        try {
            AuditLog entry = new AuditLog();
            entry.setAction(action);
            entry.setEntite(entite);
            entry.setEntiteId(entiteId == null ? null : String.valueOf(entiteId));
            entry.setDetails(details);
            entry.setUtilisateurEmail(email != null ? email : emailCourant());
            repository.save(entry);
        } catch (RuntimeException ex) {
            // Le journal ne doit jamais bloquer une operation metier.
            log.warn("Impossible d'enregistrer le journal d'audit: {}", ex.getMessage());
        }
    }

    private String emailCourant() {
        try {
            return currentUser.email();
        } catch (RuntimeException ex) {
            return "systeme";
        }
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> search(String recherche, int page, int taille) {
        String filtre = recherche == null || recherche.isBlank() ? "" : recherche.trim().toLowerCase();
        return repository.search(filtre, "%" + filtre + "%", PageRequest.of(page, taille));
    }
}
