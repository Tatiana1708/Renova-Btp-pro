package com.renova.gestion.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query("""
            select a from AuditLog a
            where (:recherche = ''
                or lower(a.action) like :motif
                or lower(coalesce(a.details, '')) like :motif
                or lower(coalesce(a.utilisateurEmail, '')) like :motif)
            order by a.creeLe desc
            """)
    Page<AuditLog> search(@Param("recherche") String recherche,
                          @Param("motif") String motif,
                          Pageable pageable);
}
