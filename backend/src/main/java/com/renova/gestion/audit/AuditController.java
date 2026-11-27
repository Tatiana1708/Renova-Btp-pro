package com.renova.gestion.audit;

import com.renova.gestion.common.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasRole('ADMIN')")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public PageResponse<AuditResponse> lister(
            @RequestParam(required = false) String recherche,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int taille) {
        Page<AuditLog> resultat = auditService.search(recherche, page, Math.min(taille, 100));
        return PageResponse.from(resultat, AuditResponse::from);
    }

    public record AuditResponse(
            Long id,
            String action,
            String entite,
            String entiteId,
            String details,
            String utilisateurEmail,
            String date
    ) {
        static AuditResponse from(AuditLog log) {
            return new AuditResponse(
                    log.getId(),
                    log.getAction(),
                    log.getEntite(),
                    log.getEntiteId(),
                    log.getDetails(),
                    log.getUtilisateurEmail(),
                    log.getCreeLe() == null ? null : log.getCreeLe().toString());
        }
    }
}
