package com.renova.gestion.cash;

import com.renova.gestion.audit.AuditService;
import com.renova.gestion.cash.dto.CashAccountRequest;
import com.renova.gestion.cash.dto.CashAccountResponse;
import com.renova.gestion.cash.dto.CashMovementRequest;
import com.renova.gestion.cash.dto.CashMovementResponse;
import com.renova.gestion.cash.dto.TresorerieResume;
import com.renova.gestion.common.ApiException;
import com.renova.gestion.common.PageResponse;
import com.renova.gestion.sales.CommercialDocument;
import com.renova.gestion.security.CurrentUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class CashService {

    private final CashAccountRepository accountRepository;
    private final CashMovementRepository movementRepository;
    private final CurrentUser currentUser;
    private final AuditService auditService;

    public CashService(CashAccountRepository accountRepository, CashMovementRepository movementRepository,
                       CurrentUser currentUser, AuditService auditService) {
        this.accountRepository = accountRepository;
        this.movementRepository = movementRepository;
        this.currentUser = currentUser;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<CashAccountResponse> comptes() {
        return accountRepository.findAllByOrderByNomAsc().stream()
                .map(a -> CashAccountResponse.from(a, soldeCompte(a)))
                .toList();
    }

    @Transactional(readOnly = true)
    public TresorerieResume resume() {
        List<CashAccountResponse> comptes = comptes();
        YearMonth mois = YearMonth.now();
        LocalDate du = mois.atDay(1);
        LocalDate au = mois.atEndOfMonth();
        return new TresorerieResume(
                comptes,
                comptes.stream().filter(CashAccountResponse::actif)
                        .map(CashAccountResponse::solde)
                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                movementRepository.totalRecettes(CashMovementType.RECETTE, du, au),
                movementRepository.totalDepenses(CashMovementType.DEPENSE, du, au));
    }

    @Transactional
    public CashAccountResponse creerCompte(CashAccountRequest request) {
        CashAccount account = new CashAccount();
        account.setNom(request.nom().trim());
        account.setType(request.type());
        account.setSoldeInitial(request.soldeInitial());
        account.setActif(request.actif());
        accountRepository.save(account);
        auditService.record("CREATION_COMPTE", "CashAccount", account.getId(),
                "Compte " + account.getNom() + " cree");
        return CashAccountResponse.from(account, soldeCompte(account));
    }

    @Transactional
    public CashAccountResponse modifierCompte(Long id, CashAccountRequest request) {
        CashAccount account = requireCompte(id);
        account.setNom(request.nom().trim());
        account.setType(request.type());
        account.setSoldeInitial(request.soldeInitial());
        account.setActif(request.actif());
        accountRepository.save(account);
        auditService.record("MODIFICATION_COMPTE", "CashAccount", id, "Compte " + account.getNom() + " modifie");
        return CashAccountResponse.from(account, soldeCompte(account));
    }

    @Transactional(readOnly = true)
    public PageResponse<CashMovementResponse> mouvements(Long compteId, CashMovementType type,
                                                         LocalDate du, LocalDate au, int page, int taille) {
        Page<CashMovement> resultat = movementRepository.rechercher(compteId == null ? -1L : compteId,
                type == null, type, du == null ? LocalDate.of(1900, 1, 1) : du,
                au == null ? LocalDate.of(2999, 12, 31) : au,
                PageRequest.of(page, Math.min(taille, 200)));
        return PageResponse.from(resultat, CashMovementResponse::from);
    }

    @Transactional
    public CashMovementResponse enregistrer(CashMovementRequest request) {
        CashAccount account = requireCompte(request.compteId());
        if (!account.isActif()) {
            throw ApiException.badRequest("Ce compte de tresorerie est desactive.");
        }
        LocalDate date = request.date() == null ? LocalDate.now() : request.date();
        CashMovement movement = new CashMovement();
        movement.setAccount(account);
        movement.setType(request.type());
        movement.setMontant(request.montant());
        movement.setDateMouvement(date);
        movement.setCategorie(request.categorie().trim());
        movement.setMotif(trim(request.motif()));
        movement.setPieceReference(trim(request.pieceReference()));
        movement.setUtilisateurEmail(currentUser.email());
        movementRepository.save(movement);
        auditService.record("MOUVEMENT_TRESORERIE", "CashMovement", movement.getId(),
                request.type() + " de " + request.montant() + " sur " + account.getNom());
        return CashMovementResponse.from(movement);
    }

    @Transactional
    public void supprimerMouvement(Long id) {
        CashMovement movement = movementRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Mouvement introuvable."));
        if (movement.getDocument() != null) {
            throw ApiException.badRequest("Ce mouvement provient d'un document commercial et ne peut pas etre supprime.");
        }
        movementRepository.delete(movement);
        auditService.record("SUPPRESSION_MOUVEMENT", "CashMovement", id,
                "Mouvement " + movement.getType() + " de " + movement.getMontant() + " supprime");
    }

    @Transactional
    public CashMovement encaisser(CashAccount account, BigDecimal montant, LocalDate date,
                                  String categorie, String motif, CommercialDocument document) {
        return enregistrerInterne(account, CashMovementType.RECETTE, montant, date, categorie, motif, document);
    }

    @Transactional
    public CashMovement decaisser(CashAccount account, BigDecimal montant, LocalDate date,
                                  String categorie, String motif, CommercialDocument document) {
        return enregistrerInterne(account, CashMovementType.DEPENSE, montant, date, categorie, motif, document);
    }

    private CashMovement enregistrerInterne(CashAccount account, CashMovementType type, BigDecimal montant,
                                            LocalDate date, String categorie, String motif,
                                            CommercialDocument document) {
        CashMovement movement = new CashMovement();
        movement.setAccount(account);
        movement.setType(type);
        movement.setMontant(montant);
        movement.setDateMouvement(date == null ? LocalDate.now() : date);
        movement.setCategorie(categorie);
        movement.setMotif(motif);
        movement.setDocument(document);
        movement.setUtilisateurEmail(currentUser.email());
        return movementRepository.save(movement);
    }

    public CashAccount requireCompte(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Compte de tresorerie introuvable."));
    }

    public BigDecimal soldeCompte(CashAccount account) {
        return account.getSoldeInitial()
                .add(movementRepository.variationCompte(account.getId(), CashMovementType.RECETTE));
    }

    @Transactional(readOnly = true)
    public BigDecimal soldeTotal() {
        BigDecimal initial = accountRepository.findAllByOrderByNomAsc().stream()
                .filter(CashAccount::isActif)
                .map(CashAccount::getSoldeInitial)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return initial.add(movementRepository.variationGlobale(CashMovementType.RECETTE));
    }

    private String trim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
