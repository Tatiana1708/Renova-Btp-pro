package com.renova.gestion.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    boolean existsByReferenceIgnoreCase(String reference);

    boolean existsByReferenceIgnoreCaseAndIdNot(String reference, Long id);

    List<Article> findByActifTrueOrderByDesignationAsc();

    /** Filtres communs a la page et au comptage, pour que le total corresponde exactement aux resultats. */
    String FILTRES = """
            where (:filtrerActif = false or a.actif = :actif)
              and (:categorie = '' or a.categorie = :categorie)
              and (:recherche = ''
                   or lower(a.reference) like :motif
                   or lower(a.designation) like :motif
                   or lower(coalesce(a.categorie, '')) like :motif)
              and (:filtrerAlerte = false
                   or (select coalesce(sum(
                            case when m.type = :entree then m.quantite
                                 when m.type = :sortie then -m.quantite
                                 else m.quantite end), 0)
                       from StockMovement m
                       where m.article.id = a.id) <= a.seuilStock)
            """;

    @Query(value = "select a from Article a " + FILTRES + " order by a.designation asc",
            countQuery = "select count(a) from Article a " + FILTRES)
    Page<Article> search(@Param("recherche") String recherche,
                         @Param("motif") String motif,
                         @Param("categorie") String categorie,
                         @Param("filtrerActif") boolean filtrerActif,
                         @Param("actif") boolean actif,
                         @Param("filtrerAlerte") boolean filtrerAlerte,
                         @Param("entree") StockMovementType entree,
                         @Param("sortie") StockMovementType sortie,
                         Pageable pageable);

    @Query("select distinct a.categorie from Article a where a.categorie is not null order by a.categorie")
    List<String> categories();
}
