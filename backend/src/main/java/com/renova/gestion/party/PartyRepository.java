package com.renova.gestion.party;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PartyRepository extends JpaRepository<Party, Long> {

    boolean existsByIdAndType(Long id, PartyType type);

    long countByType(PartyType type);

    long countByTypeAndActifTrue(PartyType type);

    java.util.List<Party> findByTypeOrderByNomAsc(PartyType type);

    boolean existsByCodeIgnoreCase(String code);

    Optional<Party> findByCodeIgnoreCase(String code);

    @Query("""
            select p from Party p
            where p.type = :type
              and (:filtrerActif = false or p.actif = :actif)
              and (:recherche = ''
                   or lower(p.nom) like :motif
                   or lower(p.code) like :motif
                   or lower(coalesce(p.email, '')) like :motif
                   or lower(coalesce(p.telephone, '')) like :motif
                   or lower(coalesce(p.ville, '')) like :motif)
            order by p.nom asc
            """)
    Page<Party> search(@Param("type") PartyType type,
                       @Param("recherche") String recherche,
                       @Param("motif") String motif,
                       @Param("filtrerActif") boolean filtrerActif,
                       @Param("actif") boolean actif,
                       Pageable pageable);
}
