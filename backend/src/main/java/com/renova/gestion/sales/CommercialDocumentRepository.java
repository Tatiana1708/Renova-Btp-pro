package com.renova.gestion.sales;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface CommercialDocumentRepository extends JpaRepository<CommercialDocument, Long> {

    long countByPartyId(Long partyId);

    boolean existsByNumero(String numero);

    boolean existsByParentIdAndTypeAndStatutNot(Long parentId, DocumentType type, DocumentStatus statut);

    List<CommercialDocument> findByParentIdAndTypeOrderByDateDocumentDesc(Long parentId, DocumentType type);

    List<CommercialDocument> findTop5ByOrderByCreeLeDesc();

    @Query("""
            select d from CommercialDocument d
            left join d.party p
            where (:sansType = true or d.type = :type)
              and (:sansStatut = true or d.statut = :statut)
              and (:partyId < 0 or p.id = :partyId)
              and d.dateDocument >= :du
              and d.dateDocument <= :au
              and (:recherche = ''
                   or lower(coalesce(d.numero, '')) like :motif
                   or lower(coalesce(p.nom, '')) like :motif)
            order by d.dateDocument desc, d.id desc
            """)
    Page<CommercialDocument> rechercher(@Param("sansType") boolean sansType,
                                        @Param("type") DocumentType type,
                                        @Param("sansStatut") boolean sansStatut,
                                        @Param("statut") DocumentStatus statut,
                                        @Param("partyId") Long partyId,
                                        @Param("du") LocalDate du,
                                        @Param("au") LocalDate au,
                                        @Param("recherche") String recherche,
                                        @Param("motif") String motif,
                                        Pageable pageable);

    @Query("""
            select coalesce(sum(d.totalTtc), 0) from CommercialDocument d
            where d.parent.id = :parentId and d.type = :recu and d.statut <> :annule
            """)
    BigDecimal montantPaye(@Param("parentId") Long parentId,
                           @Param("recu") DocumentType recu,
                           @Param("annule") DocumentStatus annule);

    @Query("""
            select coalesce(sum(d.totalTtc), 0) from CommercialDocument d
            where d.type = :type
              and d.statut in :statuts
              and d.dateDocument between :du and :au
            """)
    BigDecimal totalSurPeriode(@Param("type") DocumentType type,
                               @Param("statuts") List<DocumentStatus> statuts,
                               @Param("du") LocalDate du,
                               @Param("au") LocalDate au);

    @Query("""
            select coalesce(sum(d.totalTtc), 0) from CommercialDocument d
            where d.type = :type and d.statut in :statuts
            """)
    BigDecimal totalGlobal(@Param("type") DocumentType type,
                           @Param("statuts") List<DocumentStatus> statuts);

    List<CommercialDocument> findByTypeAndStatutIn(DocumentType type, List<DocumentStatus> statuts);

    long countByTypeAndStatut(DocumentType type, DocumentStatus statut);

    @Query("""
            select count(d) from CommercialDocument d
            where d.type = :type and d.statut in :statuts
              and d.dateDocument between :du and :au
            """)
    long totalSurPeriodeCount(@Param("type") DocumentType type,
                              @Param("statuts") List<DocumentStatus> statuts,
                              @Param("du") LocalDate du,
                              @Param("au") LocalDate au);

    @Query("""
            select d from CommercialDocument d
            where d.type = :type and d.statut in :statuts
              and d.dateDocument between :du and :au
            """)
    List<CommercialDocument> pourPeriode(@Param("type") DocumentType type,
                                         @Param("statuts") List<DocumentStatus> statuts,
                                         @Param("du") LocalDate du,
                                         @Param("au") LocalDate au);
}
