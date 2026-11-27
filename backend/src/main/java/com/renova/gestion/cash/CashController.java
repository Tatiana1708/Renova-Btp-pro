package com.renova.gestion.cash;

import com.renova.gestion.cash.dto.CashAccountRequest;
import com.renova.gestion.cash.dto.CashAccountResponse;
import com.renova.gestion.cash.dto.CashMovementRequest;
import com.renova.gestion.cash.dto.CashMovementResponse;
import com.renova.gestion.cash.dto.TresorerieResume;
import com.renova.gestion.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tresorerie")
public class CashController {

    private final CashService cashService;

    public CashController(CashService cashService) {
        this.cashService = cashService;
    }

    @GetMapping("/comptes")
    public List<CashAccountResponse> comptes() {
        return cashService.comptes();
    }

    @GetMapping("/resume")
    public TresorerieResume resume() {
        return cashService.resume();
    }

    @PostMapping("/comptes")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public CashAccountResponse creerCompte(@Valid @RequestBody CashAccountRequest request) {
        return cashService.creerCompte(request);
    }

    @PutMapping("/comptes/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CashAccountResponse modifierCompte(@PathVariable Long id,
                                              @Valid @RequestBody CashAccountRequest request) {
        return cashService.modifierCompte(id, request);
    }

    @GetMapping("/mouvements")
    public PageResponse<CashMovementResponse> mouvements(
            @RequestParam(required = false) Long compteId,
            @RequestParam(required = false) CashMovementType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int taille) {
        return cashService.mouvements(compteId, type, du, au, page, taille);
    }

    @PostMapping("/mouvements")
    @ResponseStatus(HttpStatus.CREATED)
    public CashMovementResponse enregistrer(@Valid @RequestBody CashMovementRequest request) {
        return cashService.enregistrer(request);
    }

    @DeleteMapping("/mouvements/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        cashService.supprimerMouvement(id);
    }
}
