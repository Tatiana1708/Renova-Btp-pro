package com.renova.gestion.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String action;

    @Column(length = 60)
    private String entite;

    @Column(name = "entite_id", length = 60)
    private String entiteId;

    @Column(length = 1000)
    private String details;

    @Column(name = "utilisateur_email", length = 180)
    private String utilisateurEmail;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe = Instant.now();
}
