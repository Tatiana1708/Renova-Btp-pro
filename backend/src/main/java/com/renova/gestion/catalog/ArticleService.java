package com.renova.gestion.catalog;

import com.renova.gestion.audit.AuditService;
import com.renova.gestion.catalog.dto.ArticleRequest;
import com.renova.gestion.catalog.dto.ArticleResponse;
import com.renova.gestion.catalog.dto.StockMovementRequest;
import com.renova.gestion.catalog.dto.StockMovementResponse;
import com.renova.gestion.common.ApiException;
import com.renova.gestion.common.PageResponse;
import com.renova.gestion.security.CurrentUser;
import com.renova.gestion.settings.SettingsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final StockMovementRepository movementRepository;
    private final SettingsService settingsService;
    private final CurrentUser currentUser;
    private final AuditService auditService;

    public ArticleService(ArticleRepository articleRepository, StockMovementRepository movementRepository,
                          SettingsService settingsService, CurrentUser currentUser, AuditService auditService) {
        this.articleRepository = articleRepository;
        this.movementRepository = movementRepository;
        this.settingsService = settingsService;
        this.currentUser = currentUser;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> lister(String recherche, String categorie, Boolean actif,
                                                boolean alerteSeulement, int page, int taille) {
        String filtre = recherche == null || recherche.isBlank() ? "" : recherche.trim().toLowerCase(Locale.ROOT);
        String motif = "%" + filtre + "%";
        String cat = categorie == null || categorie.isBlank() ? "" : categorie.trim();
        Page<Article> resultat = articleRepository.search(filtre, motif, cat, actif != null,
                Boolean.TRUE.equals(actif), alerteSeulement,
                StockMovementType.ENTREE, StockMovementType.SORTIE,
                PageRequest.of(page, Math.min(taille, 200)));
        return PageResponse.from(resultat, this::toResponse);
    }

    @Transactional(readOnly = true)
    public ArticleResponse obtenir(Long id) {
        return toResponse(require(id));
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> alertes() {
        return articleRepository.findByActifTrueOrderByDesignationAsc().stream()
                .map(this::toResponse)
                .filter(ArticleResponse::enAlerte)
                .sorted(Comparator.comparing(ArticleResponse::designation))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> categories() {
        return articleRepository.categories();
    }

    @Transactional
    public ArticleResponse creer(ArticleRequest request) {
        String reference = request.reference().trim().toUpperCase(Locale.ROOT);
        if (articleRepository.existsByReferenceIgnoreCase(reference)) {
            throw ApiException.conflict("Cette reference article existe deja.");
        }
        Article article = new Article();
        article.setReference(reference);
        apply(article, request);
        articleRepository.save(article);
        auditService.record("CREATION_ARTICLE", "Article", article.getId(),
                "Article " + article.getReference() + " cree");
        return toResponse(article);
    }

    @Transactional
    public ArticleResponse modifier(Long id, ArticleRequest request) {
        Article article = require(id);
        String reference = request.reference().trim().toUpperCase(Locale.ROOT);
        if (articleRepository.existsByReferenceIgnoreCaseAndIdNot(reference, id)) {
            throw ApiException.conflict("Cette reference article existe deja.");
        }
        article.setReference(reference);
        apply(article, request);
        articleRepository.save(article);
        auditService.record("MODIFICATION_ARTICLE", "Article", id, "Article " + reference + " modifie");
        return toResponse(article);
    }

    public Article require(Long id) {
        return articleRepository.findById(id).orElseThrow(() -> ApiException.notFound("Article introuvable."));
    }

    @Transactional
    public StockMovementResponse enregistrerMouvement(Long articleId, StockMovementRequest request) {
        Article article = require(articleId);
        BigDecimal quantite = request.quantite();
        if (quantite == null || quantite.compareTo(BigDecimal.ZERO) == 0) {
            throw ApiException.badRequest("La quantite doit etre differente de zero.");
        }
        if (request.type() != StockMovementType.AJUSTEMENT && quantite.compareTo(BigDecimal.ZERO) < 0) {
            throw ApiException.badRequest("La quantite doit etre positive pour une entree ou une sortie.");
        }
        if (request.type() == StockMovementType.SORTIE) {
            verifierDisponibilite(article, quantite);
        }
        StockMovement movement = enregistrer(article, request.type(), quantite,
                request.motif(), request.date() == null ? LocalDate.now() : request.date(), null);
        auditService.record("MOUVEMENT_STOCK", "Article", articleId,
                request.type() + " de " + quantite + " " + article.getUnite() + " sur " + article.getReference());
        return StockMovementResponse.from(movement);
    }

    @Transactional
    public List<StockMovementResponse> mouvements(Long articleId) {
        require(articleId);
        Page<StockMovement> page = movementRepository.findByArticleIdOrderByDateMouvementDescIdDesc(
                articleId, PageRequest.of(0, 200, Sort.by(Sort.Direction.DESC, "id")));
        return page.getContent().stream().map(StockMovementResponse::from).toList();
    }

    @Transactional
    public StockMovement enregistrer(Article article, StockMovementType type, BigDecimal quantite,
                                     String motif, LocalDate date, String documentNumero) {
        StockMovement movement = new StockMovement();
        movement.setArticle(article);
        movement.setType(type);
        movement.setQuantite(quantite);
        movement.setMotif(motif);
        movement.setDateMouvement(date == null ? LocalDate.now() : date);
        movement.setDocumentNumero(documentNumero);
        movement.setUtilisateurEmail(currentUser.email());
        return movementRepository.save(movement);
    }

    public boolean mouvementsExistentPour(String documentNumero, Long articleId) {
        return movementRepository.existsByDocumentNumeroAndArticleIdAndType(
                documentNumero, articleId, StockMovementType.SORTIE);
    }

    public BigDecimal quantiteDisponible(Article article) {
        return movementRepository.quantiteDisponible(article.getId(),
                StockMovementType.ENTREE, StockMovementType.SORTIE);
    }

    public void verifierDisponibilite(Article article, BigDecimal quantite) {
        if (settingsService.getEntity().isAutoriserStockNegatif()) {
            return;
        }
        BigDecimal disponible = quantiteDisponible(article);
        if (disponible.compareTo(quantite) < 0) {
            throw ApiException.conflict("Stock insuffisant pour " + article.getReference()
                    + " : disponible " + disponible.stripTrailingZeros().toPlainString()
                    + ", demande " + quantite.stripTrailingZeros().toPlainString() + ".");
        }
    }

    public ArticleResponse toResponse(Article article) {
        return ArticleResponse.from(article, quantiteDisponible(article));
    }

    private void apply(Article article, ArticleRequest request) {
        article.setDesignation(request.designation().trim());
        article.setUnite(request.unite().trim());
        article.setCategorie(request.categorie() == null || request.categorie().isBlank()
                ? null : request.categorie().trim());
        article.setPrixUnitaire(request.prixUnitaire());
        article.setPrixAchat(request.prixAchat());
        article.setSeuilStock(request.seuilStock());
        article.setActif(request.actif());
    }
}
