package com.renova.gestion.cash;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface CashMovementRepository extends JpaRepository<CashMovement, Long> {

    @Query("""
            select coalesce(sum(case when m.type = :recette then m.montant else -m.montant end), 0)
            from CashMovement m where m.account.id = :accountId
            """)
    BigDecimal variationCompte(@Param("accountId") Long accountId,
                               @Param("recette") CashMovementType recette);

    @Query("""
            select coalesce(sum(case when m.type = :recette then m.montant else -m.montant end), 0)
            from CashMovement m
            """)
    BigDecimal variationGlobale(@Param("recette") CashMovementType recette);

    @Query("""
            select m from CashMovement m
            left join fetch m.document
            where (:compteId < 0 or m.account.id = :compteId)
              and (:sansType = true or m.type = :type)
              and m.dateMouvement >= :du
              and m.dateMouvement <= :au
            order by m.dateMouvement desc, m.id desc
            """)
    Page<CashMovement> rechercher(@Param("compteId") Long compteId,
                                  @Param("sansType") boolean sansType,
                                  @Param("type") CashMovementType type,
                                  @Param("du") LocalDate du,
                                  @Param("au") LocalDate au,
                                  Pageable pageable);

    java.util.List<CashMovement> findAllByOrderByDateMouvementDescIdDesc();

    @Query("""
            select coalesce(sum(case when m.type = :recette then m.montant else 0 end), 0)
            from CashMovement m where m.dateMouvement between :du and :au
            """)
    BigDecimal totalRecettes(@Param("recette") CashMovementType recette,
                             @Param("du") LocalDate du,
                             @Param("au") LocalDate au);

    @Query("""
            select coalesce(sum(case when m.type = :depense then m.montant else 0 end), 0)
            from CashMovement m where m.dateMouvement between :du and :au
            """)
    BigDecimal totalDepenses(@Param("depense") CashMovementType depense,
                             @Param("du") LocalDate du,
                             @Param("au") LocalDate au);
}
