package com.renova.gestion.sales;

import com.renova.gestion.audit.AuditService;
import com.renova.gestion.catalog.Article;
import com.renova.gestion.catalog.ArticleService;
import com.renova.gestion.catalog.StockMovementType;
import com.renova.gestion.cash.CashAccount;
import com.renova.gestion.cash.CashService;
import com.renova.gestion.common.ApiException;
import com.renova.gestion.common.PageResponse;
import com.renova.gestion.party.Party;
import com.renova.gestion.party.PartyService;
import com.renova.gestion.party.PartyType;
import com.renova.gestion.sales.dto.DocumentLineRequest;
import com.renova.gestion.sales.dto.DocumentRequest;
import com.renova.gestion.sales.dto.DocumentResponse;
import com.renova.gestion.sales.dto.DocumentSummary;
import com.renova.gestion.sales.dto.PaymentRequest;
import com.renova.gestion.security.CurrentUser;
import com.renova.gestion.settings.CompanySettings;
import com.renova.gestion.settings.SettingsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class DocumentService {

    private static final BigDecimal CENT = new BigDecimal("100");
    private static final List<DocumentStatus> STATUTS_VENTE = List.of(
            DocumentStatus.EMIS, DocumentStatus.ACCEPTE, DocumentStatus.PARTIELLEMENT_PAYE, DocumentStatus.PAYE);

    private final CommercialDocumentRepository repository;
    private final PartyService partyService;
    private final ArticleService articleService;
    private final SettingsService settingsService;
    private final NumberingService numberingService;
    private final CashService cashService;
    private final CurrentUser currentUser;
    private final AuditService auditService;

    public DocumentService(CommercialDocumentRepository repository, PartyService partyService,
                           ArticleService articleService, SettingsService settingsService,
                           NumberingService numberingService, CashService cashService,
                           CurrentUser currentUser, AuditService auditService) {
        this.repository = repository;
        this.partyService = partyService;
        this.articleService = articleService;
        this.settingsService = settingsService;
        this.numberingService = numberingService;
        this.cashService = cashService;
        this.currentUser = currentUser;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<DocumentSummary> lister(DocumentType type, DocumentStatus statut, Long partyId,
                                                LocalDate du, LocalDate au, String recherche,
                                                int page, int taille) {
        String filtre = recherche == null || recherche.isBlank() ? "" : recherche.trim().toLowerCase(Locale.ROOT);
        Page<CommercialDocument> resultat = repository.rechercher(type == null, type, statut == null, statut,
                partyId == null ? -1L : partyId, du == null ? LocalDate.of(1900, 1, 1) : du,
                au == null ? LocalDate.of(2999, 12, 31) : au,
                filtre, "%" + filtre + "%", PageRequest.of(page, Math.min(taille, 100)));
        return PageResponse.from(resultat, this::toSummary);
    }

    @Transactional(readOnly = true)
    public DocumentResponse obtenir(Long id) {
        CommercialDocument doc = require(id);
        return DocumentResponse.from(doc, montantPaye(doc));
    }

    @Transactional
    public DocumentResponse creer(DocumentRequest request) {
        if (request.type() == DocumentType.RECU) {
            throw ApiException.badRequest("Les recus sont generes automatiquement lors d'un encaissement.");
        }
        if (request.partyId() == null) {
            throw ApiException.badRequest("Le tiers est obligatoire.");
        }
        CommercialDocument doc = new CommercialDocument();
        doc.setType(request.type());
        doc.setStatut(DocumentStatus.BROUILLON);
        doc.setParty(resoudreTiers(request.type(), request.partyId()));
        doc.setDateDocument(request.dateDocument() == null ? LocalDate.now() : request.dateDocument());
        doc.setDateEcheance(request.dateEcheance());
        doc.setTauxTva(resoudreTauxTva(request.tauxTva()));
        doc.setRemiseGlobale(normaliserRemise(request.remiseGlobale()));
        doc.setNotes(trim(request.notes()));
        doc.setConditions(trim(request.conditions()));
        appliquerEntete(doc, request);
        doc.setCreePar(currentUser.email());
        doc.remplacerLignes(construireLignes(request.lignes()));
        recalculer(doc);
        repository.save(doc);
        auditService.record("CREATION_DOCUMENT", "CommercialDocument", doc.getId(),
                doc.getType().getLibelle() + " brouillon pour " + doc.getParty().getNom());
        return DocumentResponse.from(doc, BigDecimal.ZERO);
    }

    @Transactional
    public DocumentResponse modifier(Long id, DocumentRequest request) {
        CommercialDocument doc = require(id);
        if (doc.getStatut() != DocumentStatus.BROUILLON) {
            throw ApiException.conflict("Seul un document au statut brouillon peut etre modifie.");
        }
        if (request.type() != doc.getType()) {
            throw ApiException.badRequest("Le type du document ne peut pas etre modifie.");
        }
        if (request.partyId() == null) {
            throw ApiException.badRequest("Le tiers est obligatoire.");
        }
        doc.setParty(resoudreTiers(doc.getType(), request.partyId()));
        doc.setDateDocument(request.dateDocument() == null ? doc.getDateDocument() : request.dateDocument());
        doc.setDateEcheance(request.dateEcheance());
        doc.setTauxTva(resoudreTauxTva(request.tauxTva()));
        doc.setRemiseGlobale(normaliserRemise(request.remiseGlobale()));
        doc.setNotes(trim(request.notes()));
        doc.setConditions(trim(request.conditions()));
        appliquerEntete(doc, request);
        doc.remplacerLignes(construireLignes(request.lignes()));
        recalculer(doc);
        repository.save(doc);
        auditService.record("MODIFICATION_DOCUMENT", "CommercialDocument", id,
                "Brouillon " + doc.getType().getLibelle() + " modifie");
        return DocumentResponse.from(doc, BigDecimal.ZERO);
    }

    @Transactional
    public DocumentResponse emettre(Long id) {
        CommercialDocument doc = require(id);
        if (doc.getStatut() != DocumentStatus.BROUILLON) {
            throw ApiException.conflict("Ce document a deja ete emis.");
        }
        if (doc.getLignes().isEmpty()) {
            throw ApiException.badRequest("Ajoutez au moins une ligne avant d'emettre le document.");
        }
        if (doc.getParty() == null) {
            throw ApiException.badRequest("Le tiers est obligatoire pour emettre le document.");
        }
        doc.setNumero(numberingService.prochainNumero(doc.getType(), doc.getDateDocument().getYear()));

        if (doc.getType() == DocumentType.FACTURE) {
            sortirStock(doc);
        }
        doc.setStatut(DocumentStatus.EMIS);
        doc.setEmisLe(Instant.now());
        repository.save(doc);
        auditService.record("EMISSION_DOCUMENT", "CommercialDocument", id,
                doc.getType().getLibelle() + " " + doc.getNumero() + " emis");
        return DocumentResponse.from(doc, BigDecimal.ZERO);
    }

    @Transactional
    public DocumentResponse convertirEnFacture(Long devisId) {
        CommercialDocument devis = require(devisId);
        if (devis.getType() != DocumentType.DEVIS) {
            throw ApiException.badRequest("Seul un devis peut etre converti en facture.");
        }
        if (devis.getStatut() != DocumentStatus.EMIS && devis.getStatut() != DocumentStatus.ACCEPTE) {
            throw ApiException.conflict("Le devis doit etre emis et accepte pour etre converti.");
        }
        if (repository.existsByParentIdAndTypeAndStatutNot(devisId, DocumentType.FACTURE, DocumentStatus.ANNULE)) {
            throw ApiException.conflict("Ce devis a deja ete converti en facture.");
        }
        if (devis.getLignes().isEmpty()) {
            throw ApiException.conflict("Le devis ne contient aucune ligne.");
        }

        CommercialDocument facture = new CommercialDocument();
        facture.setType(DocumentType.FACTURE);
        facture.setStatut(DocumentStatus.BROUILLON);
        facture.setParty(devis.getParty());
        facture.setDateDocument(LocalDate.now());
        facture.setDateEcheance(devis.getDateEcheance());
        facture.setTauxTva(devis.getTauxTva());
        facture.setRemiseGlobale(devis.getRemiseGlobale());
        facture.setNotes(devis.getNotes());
        facture.setConditions(devis.getConditions());
        facture.setObjet(devis.getObjet());
        facture.setReferenceExterne(devis.getNumero());
        facture.setValiditeJours(devis.getValiditeJours());
        facture.setDelaiEstimation(devis.getDelaiEstimation());
        facture.setModalitesPaiement(devis.getModalitesPaiement());
        facture.setLieuLivraison(devis.getLieuLivraison());
        facture.setDateSouhaitee(devis.getDateSouhaitee());
        facture.setConditionsLivraison(devis.getConditionsLivraison());
        facture.setParent(devis);
        facture.setCreePar(currentUser.email());

        List<DocumentLine> copies = new ArrayList<>();
        for (DocumentLine ligne : devis.getLignes()) {
            DocumentLine copie = new DocumentLine();
            copie.setArticle(ligne.getArticle());
            copie.setDesignation(ligne.getDesignation());
            copie.setUnite(ligne.getUnite());
            copie.setQuantite(ligne.getQuantite());
            copie.setPrixUnitaire(ligne.getPrixUnitaire());
            copie.setRemise(ligne.getRemise());
            copie.setTotalLigne(ligne.getTotalLigne());
            copies.add(copie);
        }
        facture.remplacerLignes(copies);
        recalculer(facture);
        repository.save(facture);

        devis.setStatut(DocumentStatus.ACCEPTE);
        repository.save(devis);

        auditService.record("CONVERSION_DEVIS", "CommercialDocument", facture.getId(),
                "Devis " + devis.getNumero() + " converti en facture brouillon");
        return DocumentResponse.from(facture, BigDecimal.ZERO);
    }

    @Transactional(readOnly = true)
    public List<DocumentSummary> paiements(Long factureId) {
        require(factureId);
        return repository.findByParentIdAndTypeOrderByDateDocumentDesc(factureId, DocumentType.RECU).stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional
    public DocumentResponse enregistrerPaiement(Long factureId, PaymentRequest request) {
        CommercialDocument facture = require(factureId);
        if (facture.getType() != DocumentType.FACTURE) {
            throw ApiException.badRequest("Un paiement ne peut etre enregistre que sur une facture.");
        }
        if (facture.getStatut() != DocumentStatus.EMIS
                && facture.getStatut() != DocumentStatus.PARTIELLEMENT_PAYE) {
            throw ApiException.conflict("Cette facture n'accepte pas de paiement dans son statut actuel.");
        }
        BigDecimal dejaPaye = montantPaye(facture);
        BigDecimal reste = facture.getTotalTtc().subtract(dejaPaye);
        if (request.montant().compareTo(reste) > 0) {
            throw ApiException.badRequest("Le montant depasse le reste a payer ("
                    + reste.setScale(2, RoundingMode.HALF_UP).toPlainString() + ").");
        }
        CashAccount compte = cashService.requireCompte(request.compteId());
        if (!compte.isActif()) {
            throw ApiException.badRequest("Ce compte de tresorerie est desactive.");
        }

        LocalDate date = request.date() == null ? LocalDate.now() : request.date();

        CommercialDocument recu = new CommercialDocument();
        recu.setType(DocumentType.RECU);
        recu.setStatut(DocumentStatus.EMIS);
        recu.setNumero(numberingService.prochainNumero(DocumentType.RECU, date.getYear()));
        recu.setParty(facture.getParty());
        recu.setDateDocument(date);
        recu.setTauxTva(BigDecimal.ZERO);
        recu.setRemiseGlobale(BigDecimal.ZERO);
        recu.setParent(facture);
        recu.setCreePar(currentUser.email());
        recu.setEmisLe(Instant.now());
        recu.setNotes("Reglement " + facture.getNumero()
                + (request.modePaiement() == null ? "" : " - " + request.modePaiement())
                + (request.reference() == null ? "" : " - Ref " + request.reference()));

        DocumentLine ligne = new DocumentLine();
        ligne.setDesignation("Reglement facture " + facture.getNumero());
        ligne.setUnite("U");
        ligne.setQuantite(BigDecimal.ONE);
        ligne.setPrixUnitaire(request.montant());
        ligne.setRemise(BigDecimal.ZERO);
        ligne.setTotalLigne(request.montant().setScale(2, RoundingMode.HALF_UP));
        recu.ajouterLigne(ligne);
        recalcTotaux(recu);
        repository.save(recu);

        cashService.encaisser(compte, request.montant(), date, "Encaissement client",
                "Reglement facture " + facture.getNumero(), recu);

        BigDecimal nouveauPaye = dejaPaye.add(request.montant());
        facture.setStatut(nouveauPaye.compareTo(facture.getTotalTtc()) >= 0
                ? DocumentStatus.PAYE
                : DocumentStatus.PARTIELLEMENT_PAYE);
        repository.save(facture);

        auditService.record("ENREGISTREMENT_PAIEMENT", "CommercialDocument", facture.getId(),
                "Paiement de " + request.montant() + " sur " + facture.getNumero()
                        + " (recu " + recu.getNumero() + ")");
        return DocumentResponse.from(facture, nouveauPaye);
    }

    @Transactional
    public DocumentResponse annuler(Long id, String motif) {
        CommercialDocument doc = require(id);
        if (doc.getStatut() == DocumentStatus.ANNULE) {
            throw ApiException.conflict("Ce document est deja annule.");
        }
        if (doc.getType() == DocumentType.RECU) {
            throw ApiException.badRequest("Un recu ne peut pas etre annule depuis ce module.");
        }
        BigDecimal paye = montantPaye(doc);
        if (doc.getType() == DocumentType.FACTURE && paye.compareTo(BigDecimal.ZERO) > 0) {
            throw ApiException.conflict("Des paiements existent sur cette facture : annulation impossible.");
        }
        if (doc.getStatut() == DocumentStatus.PAYE && !currentUser.isAdmin()) {
            throw ApiException.forbidden("Seul un administrateur peut annuler un document paye.");
        }
        if (doc.getType() == DocumentType.FACTURE && doc.getEmisLe() != null) {
            restaurerStock(doc);
        }
        doc.setStatut(DocumentStatus.ANNULE);
        doc.setMotifAnnulation(motif.trim());
        repository.save(doc);
        auditService.record("ANNULATION_DOCUMENT", "CommercialDocument", id,
                (doc.getNumero() == null ? "Brouillon" : doc.getNumero()) + " annule : " + motif.trim());
        return DocumentResponse.from(doc, paye);
    }

    @Transactional
    public void supprimerBrouillon(Long id) {
        CommercialDocument doc = require(id);
        if (doc.getStatut() != DocumentStatus.BROUILLON) {
            throw ApiException.conflict("Seul un brouillon peut etre supprime. Utilisez l'annulation pour un document emis.");
        }
        repository.delete(doc);
        auditService.record("SUPPRESSION_BROUILLON", "CommercialDocument", id,
                "Brouillon " + doc.getType().getLibelle() + " supprime");
    }

    public CommercialDocument require(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Document introuvable."));
    }

    public BigDecimal montantPaye(CommercialDocument doc) {
        if (doc.getType() != DocumentType.FACTURE && doc.getType() != DocumentType.RECU) {
            return BigDecimal.ZERO;
        }
        if (doc.getType() == DocumentType.RECU) {
            return doc.getTotalTtc();
        }
        return repository.montantPaye(doc.getId(), DocumentType.RECU, DocumentStatus.ANNULE);
    }

    public DocumentSummary toSummary(CommercialDocument doc) {
        return DocumentSummary.from(doc, montantPaye(doc));
    }

    public List<DocumentStatus> statutsVente() {
        return STATUTS_VENTE;
    }

    private Party resoudreTiers(DocumentType type, Long partyId) {
        Party party = partyService.require(partyId);
        PartyType attendu = type == DocumentType.BON_COMMANDE ? PartyType.FOURNISSEUR : PartyType.CLIENT;
        if (party.getType() != attendu) {
            throw ApiException.badRequest(type == DocumentType.BON_COMMANDE
                    ? "Un bon de commande doit etre adresse a un fournisseur."
                    : "Le tiers selectionne doit etre un client.");
        }
        if (!party.isActif()) {
            throw ApiException.badRequest("Ce tiers est desactive.");
        }
        return party;
    }

    private List<DocumentLine> construireLignes(List<DocumentLineRequest> demandes) {
        if (demandes == null || demandes.isEmpty()) {
            throw ApiException.badRequest("Ajoutez au moins une ligne au document.");
        }
        List<DocumentLine> lignes = new ArrayList<>();
        for (DocumentLineRequest demande : demandes) {
            Article article = demande.articleId() == null ? null : articleService.require(demande.articleId());
            String designation = trim(demande.designation());
            if (designation == null) {
                if (article == null) {
                    throw ApiException.badRequest("Chaque ligne doit avoir une designation ou un article.");
                }
                designation = article.getDesignation();
            }
            BigDecimal prix = demande.prixUnitaire();
            if (prix == null) {
                if (article == null) {
                    throw ApiException.badRequest("Chaque ligne libre doit avoir un prix unitaire.");
                }
                prix = article.getPrixUnitaire();
            }
            BigDecimal remise = normaliserRemise(demande.remise());

            DocumentLine ligne = new DocumentLine();
            ligne.setArticle(article);
            ligne.setDesignation(designation);
            ligne.setUnite(unite(demande.unite(), article));
            ligne.setQuantite(demande.quantite());
            ligne.setPrixUnitaire(prix);
            ligne.setRemise(remise);
            BigDecimal brut = demande.quantite().multiply(prix);
            BigDecimal net = brut.subtract(brut.multiply(remise).divide(CENT, 6, RoundingMode.HALF_UP));
            ligne.setTotalLigne(net.setScale(2, RoundingMode.HALF_UP));
            lignes.add(ligne);
        }
        return lignes;
    }

    private void appliquerEntete(CommercialDocument doc, DocumentRequest request) {
        doc.setObjet(trim(request.objet()));
        doc.setReferenceExterne(trim(request.referenceExterne()));
        doc.setValiditeJours(request.validiteJours());
        doc.setDelaiEstimation(trim(request.delaiEstimation()));
        doc.setModalitesPaiement(trim(request.modalitesPaiement()));
        doc.setModePaiement(trim(request.modePaiement()));
        doc.setReferencePaiement(trim(request.referencePaiement()));
        doc.setLieuLivraison(trim(request.lieuLivraison()));
        doc.setDateSouhaitee(request.dateSouhaitee());
        doc.setConditionsLivraison(trim(request.conditionsLivraison()));
    }

    private String unite(String uniteDemandee, Article article) {
        String valeur = trim(uniteDemandee);
        if (valeur != null) {
            return valeur;
        }
        if (article != null && article.getUnite() != null && !article.getUnite().isBlank()) {
            return article.getUnite();
        }
        return "U";
    }

    private void recalculer(CommercialDocument doc) {
        recalcTotaux(doc);
    }

    private void recalcTotaux(CommercialDocument doc) {
        BigDecimal sousTotal = doc.getLignes().stream()
                .map(DocumentLine::getTotalLigne)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remise = doc.getRemiseGlobale() == null ? BigDecimal.ZERO : doc.getRemiseGlobale();
        BigDecimal montantRemise = sousTotal.multiply(remise).divide(CENT, 2, RoundingMode.HALF_UP);
        BigDecimal ht = sousTotal.subtract(montantRemise).setScale(2, RoundingMode.HALF_UP);
        BigDecimal taux = doc.getTauxTva() == null ? BigDecimal.ZERO : doc.getTauxTva();
        BigDecimal tva = ht.multiply(taux).divide(CENT, 2, RoundingMode.HALF_UP);
        doc.setTotalHt(ht);
        doc.setTotalTva(tva);
        doc.setTotalTtc(ht.add(tva).setScale(2, RoundingMode.HALF_UP));
    }

    private void sortirStock(CommercialDocument doc) {
        List<DocumentLine> avecArticle = doc.getLignes().stream()
                .filter(l -> l.getArticle() != null)
                .toList();
        for (DocumentLine ligne : avecArticle) {
            articleService.verifierDisponibilite(ligne.getArticle(), ligne.getQuantite());
        }
        for (DocumentLine ligne : avecArticle) {
            if (!articleService.mouvementsExistentPour(doc.getNumero(), ligne.getArticle().getId())) {
                articleService.enregistrer(ligne.getArticle(), StockMovementType.SORTIE, ligne.getQuantite(),
                        "Sortie sur facture " + doc.getNumero(), doc.getDateDocument(), doc.getNumero());
            }
        }
    }

    private void restaurerStock(CommercialDocument doc) {
        for (DocumentLine ligne : doc.getLignes()) {
            if (ligne.getArticle() != null) {
                articleService.enregistrer(ligne.getArticle(), StockMovementType.ENTREE, ligne.getQuantite(),
                        "Annulation facture " + doc.getNumero(), LocalDate.now(), doc.getNumero());
            }
        }
    }

    private BigDecimal resoudreTauxTva(BigDecimal demande) {
        if (demande != null) {
            return demande;
        }
        CompanySettings settings = settingsService.getEntity();
        return settings.getTauxTva() == null ? BigDecimal.ZERO : settings.getTauxTva();
    }

    private BigDecimal normaliserRemise(BigDecimal remise) {
        if (remise == null) {
            return BigDecimal.ZERO;
        }
        return remise.max(BigDecimal.ZERO).min(CENT);
    }

    private String trim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
