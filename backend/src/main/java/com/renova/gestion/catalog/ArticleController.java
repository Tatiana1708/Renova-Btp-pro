package com.renova.gestion.catalog;

import com.renova.gestion.catalog.dto.ArticleRequest;
import com.renova.gestion.catalog.dto.ArticleResponse;
import com.renova.gestion.catalog.dto.StockMovementRequest;
import com.renova.gestion.catalog.dto.StockMovementResponse;
import com.renova.gestion.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    public PageResponse<ArticleResponse> lister(
            @RequestParam(required = false) String recherche,
            @RequestParam(required = false) String categorie,
            @RequestParam(required = false) Boolean actif,
            @RequestParam(defaultValue = "false") boolean alerteSeulement,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return articleService.lister(recherche, categorie, actif, alerteSeulement, page, taille);
    }

    @GetMapping("/alertes")
    public List<ArticleResponse> alertes() {
        return articleService.alertes();
    }

    @GetMapping("/categories")
    public List<String> categories() {
        return articleService.categories();
    }

    @GetMapping("/{id}")
    public ArticleResponse obtenir(@PathVariable Long id) {
        return articleService.obtenir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponse creer(@Valid @RequestBody ArticleRequest request) {
        return articleService.creer(request);
    }

    @PutMapping("/{id}")
    public ArticleResponse modifier(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return articleService.modifier(id, request);
    }

    @GetMapping("/{id}/mouvements")
    public List<StockMovementResponse> mouvements(@PathVariable Long id) {
        return articleService.mouvements(id);
    }

    @PostMapping("/{id}/mouvements")
    @ResponseStatus(HttpStatus.CREATED)
    public StockMovementResponse mouvement(@PathVariable Long id,
                                           @Valid @RequestBody StockMovementRequest request) {
        return articleService.enregistrerMouvement(id, request);
    }
}
