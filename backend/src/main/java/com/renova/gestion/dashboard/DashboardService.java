package com.renova.gestion.dashboard;

import com.renova.gestion.cash.CashMovementRepository;
import com.renova.gestion.cash.CashMovementType;
import com.renova.gestion.cash.CashService;
import com.renova.gestion.catalog.ArticleService;
import com.renova.gestion.catalog.dto.ArticleResponse;
import com.renova.gestion.dashboard.dto.DashboardResponse;
import com.renova.gestion.party.PartyRepository;
import com.renova.gestion.party.PartyType;
import com.renova.gestion.sales.CommercialDocumentRepository;
import com.renova.gestion.sales.DocumentService;
import com.renova.gestion.sales.DocumentStatus;
import com.renova.gestion.sales.DocumentType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class DashboardService {

    private static final List<DocumentStatus> STATUTS_CA = List.of(
            DocumentStatus.EMIS, DocumentStatus.PARTIELLEMENT_PAYE, DocumentStatus.PAYE);

    private final CommercialDocumentRepository documentRepository;
    private final CashService cashService;
    private final CashMovementRepository cashMovementRepository;
    private final ArticleService articleService;
    private final PartyRepository partyRepository;
    private final DocumentService documentService;

    public DashboardService(CommercialDocumentRepository documentRepository, CashService cashService,
                            CashMovementRepository cashMovementRepository, ArticleService articleService,
                            PartyRepository partyRepository, DocumentService documentService) {
        this.documentRepository = documentRepository;
        this.cashService = cashService;
        this.cashMovementRepository = cashMovementRepository;
        this.articleService = articleService;
        this.partyRepository = partyRepository;
        this.documentService = documentService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse resume() {
        LocalDate aujourdHui = LocalDate.now();
        YearMonth moisCourant = YearMonth.from(aujourdHui);
        LocalDate debutMois = moisCourant.atDay(1);
        LocalDate finMois = moisCourant.atEndOfMonth();
        LocalDate debutAnnee = LocalDate.of(aujourdHui.getYear(), 1, 1);
        LocalDate finAnnee = LocalDate.of(aujourdHui.getYear(), 12, 31);

        BigDecimal caMois = documentRepository.totalSurPeriode(DocumentType.FACTURE, STATUTS_CA, debutMois, finMois);
        BigDecimal caAnnee = documentRepository.totalSurPeriode(DocumentType.FACTURE, STATUTS_CA, debutAnnee, finAnnee);
        BigDecimal encours = documentRepository.findByTypeAndStatutIn(DocumentType.FACTURE,
                        List.of(DocumentStatus.EMIS, DocumentStatus.PARTIELLEMENT_PAYE))
                .stream()
                .map(doc -> doc.getTotalTtc().subtract(documentService.montantPaye(doc)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<ArticleResponse> alertes = articleService.alertes();

        DashboardResponse.Indicateurs indicateurs = new DashboardResponse.Indicateurs(
                caMois,
                caAnnee,
                encours,
                cashService.soldeTotal(),
                cashMovementRepository.totalRecettes(CashMovementType.RECETTE, debutMois, finMois),
                cashMovementRepository.totalDepenses(CashMovementType.DEPENSE, debutMois, finMois),
                alertes.size(),
                partyRepository.countByTypeAndActifTrue(PartyType.CLIENT),
                documentRepository.totalSurPeriodeCount(DocumentType.FACTURE, STATUTS_CA, debutMois, finMois),
                documentRepository.countByTypeAndStatut(DocumentType.DEVIS, DocumentStatus.EMIS));

        return new DashboardResponse(
                indicateurs,
                evolutionVentes(moisCourant),
                alertes.stream().limit(8).toList(),
                documentRepository.findTop5ByOrderByCreeLeDesc().stream()
                        .map(documentService::toSummary)
                        .toList(),
                cashService.comptes());
    }

    private List<DashboardResponse.PointVente> evolutionVentes(YearMonth moisCourant) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH);
        List<DashboardResponse.PointVente> points = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth mois = moisCourant.minusMonths(i);
            BigDecimal montant = documentRepository.totalSurPeriode(DocumentType.FACTURE, STATUTS_CA,
                    mois.atDay(1), mois.atEndOfMonth());
            points.add(new DashboardResponse.PointVente(
                    mois.toString(),
                    capitaliser(mois.atDay(1).format(format)),
                    montant));
        }
        return points;
    }

    private String capitaliser(String valeur) {
        return valeur.isEmpty() ? valeur : Character.toUpperCase(valeur.charAt(0)) + valeur.substring(1);
    }
}
