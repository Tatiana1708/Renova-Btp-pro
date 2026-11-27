package com.renova.gestion.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    Page<StockMovement> findByArticleIdOrderByDateMouvementDescIdDesc(Long articleId, Pageable pageable);

    boolean existsByDocumentNumeroAndArticleIdAndType(String documentNumero, Long articleId, StockMovementType type);

    boolean existsByDocumentNumero(String documentNumero);

    @Query("""
            select coalesce(sum(
                case when m.type = :entree then m.quantite
                     when m.type = :sortie then -m.quantite
                     else m.quantite end), 0)
            from StockMovement m
            where m.article.id = :articleId
            """)
    BigDecimal quantiteDisponible(@Param("articleId") Long articleId,
                                  @Param("entree") StockMovementType entree,
                                  @Param("sortie") StockMovementType sortie);
}
