package com.renova.gestion.export;

import com.renova.gestion.cash.CashMovement;
import com.renova.gestion.cash.CashMovementRepository;
import com.renova.gestion.catalog.Article;
import com.renova.gestion.catalog.ArticleRepository;
import com.renova.gestion.catalog.ArticleService;
import com.renova.gestion.common.ApiException;
import com.renova.gestion.party.Party;
import com.renova.gestion.party.PartyRepository;
import com.renova.gestion.party.PartyType;
import com.renova.gestion.sales.CommercialDocument;
import com.renova.gestion.sales.CommercialDocumentRepository;
import com.renova.gestion.sales.DocumentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ExportService {

    private static final String SEPARATEUR = ";";

    private final PartyRepository partyRepository;
    private final ArticleRepository articleRepository;
    private final ArticleService articleService;
    private final CommercialDocumentRepository documentRepository;
    private final CashMovementRepository cashMovementRepository;
    private final DocumentService documentService;

    public ExportService(PartyRepository partyRepository, ArticleRepository articleRepository,
                         ArticleService articleService, CommercialDocumentRepository documentRepository,
                         CashMovementRepository cashMovementRepository, DocumentService documentService) {
        this.partyRepository = partyRepository;
        this.articleRepository = articleRepository;
        this.articleService = articleService;
        this.documentRepository = documentRepository;
        this.cashMovementRepository = cashMovementRepository;
        this.documentService = documentService;
    }

    @Transactional(readOnly = true)
    public CsvFile exporter(String type) {
        return switch (type) {
            case "clients" -> new CsvFile("clients.csv", tiers(PartyType.CLIENT));
            case "fournisseurs" -> new CsvFile("fournisseurs.csv", tiers(PartyType.FOURNISSEUR));
            case "articles" -> new CsvFile("articles.csv", articles());
            case "documents" -> new CsvFile("documents.csv", documents());
            case "tresorerie" -> new CsvFile("tresorerie.csv", tresorerie());
            default -> throw ApiException.badRequest("Type d'export inconnu.");
        };
    }

    private String tiers(PartyType type) {
        StringBuilder csv = entete("Code", "Nom", "Contact", "Email", "Telephone", "Ville", "Pays",
                "Numero contribuable", "Actif");
        for (Party party : partyRepository.findByTypeOrderByNomAsc(type)) {
            ligne(csv, party.getCode(), party.getNom(), party.getPersonneContact(), party.getEmail(),
                    party.getTelephone(), party.getVille(), party.getPays(), party.getNumeroContribuable(),
                    party.isActif() ? "Oui" : "Non");
        }
        return csv.toString();
    }

    private String articles() {
        StringBuilder csv = entete("Reference", "Designation", "Categorie", "Unite", "Prix unitaire",
                "Seuil", "Stock disponible", "En alerte", "Actif");
        for (Article article : articleRepository.findByActifTrueOrderByDesignationAsc()) {
            BigDecimal stock = articleService.quantiteDisponible(article);
            ligne(csv, article.getReference(), article.getDesignation(), article.getCategorie(), article.getUnite(),
                    nombre(article.getPrixUnitaire()), nombre(article.getSeuilStock()), nombre(stock),
                    stock.compareTo(article.getSeuilStock()) <= 0 ? "Oui" : "Non",
                    article.isActif() ? "Oui" : "Non");
        }
        return csv.toString();
    }

    private String documents() {
        StringBuilder csv = entete("Type", "Numero", "Statut", "Tiers", "Date", "Echeance",
                "Total HT", "TVA", "Total TTC", "Paye", "Reste");
        List<CommercialDocument> documents = documentRepository.findAll();
        for (CommercialDocument doc : documents) {
            BigDecimal paye = documentService.montantPaye(doc);
            BigDecimal reste = doc.getTotalTtc().subtract(paye);
            ligne(csv, doc.getType().getLibelle(), doc.getNumero(), doc.getStatut().getLibelle(),
                    doc.getParty() == null ? null : doc.getParty().getNom(),
                    doc.getDateDocument() == null ? null : doc.getDateDocument().toString(),
                    doc.getDateEcheance() == null ? null : doc.getDateEcheance().toString(),
                    nombre(doc.getTotalHt()), nombre(doc.getTotalTva()), nombre(doc.getTotalTtc()),
                    nombre(paye), nombre(reste.max(BigDecimal.ZERO)));
        }
        return csv.toString();
    }

    private String tresorerie() {
        StringBuilder csv = entete("Date", "Compte", "Type", "Categorie", "Montant", "Motif",
                "Document", "Piece", "Utilisateur");
        for (CashMovement movement : cashMovementRepository.findAllByOrderByDateMouvementDescIdDesc()) {
            ligne(csv, movement.getDateMouvement() == null ? null : movement.getDateMouvement().toString(),
                    movement.getAccount().getNom(), movement.getType().getLibelle(), movement.getCategorie(),
                    nombre(movement.getMontant()), movement.getMotif(),
                    movement.getDocument() == null ? null : movement.getDocument().getNumero(),
                    movement.getPieceReference(), movement.getUtilisateurEmail());
        }
        return csv.toString();
    }

    private StringBuilder entete(String... colonnes) {
        StringBuilder csv = new StringBuilder("\uFEFF");
        for (int i = 0; i < colonnes.length; i++) {
            if (i > 0) {
                csv.append(SEPARATEUR);
            }
            csv.append(echapper(colonnes[i]));
        }
        csv.append("\r\n");
        return csv;
    }

    private void ligne(StringBuilder csv, Object... valeurs) {
        for (int i = 0; i < valeurs.length; i++) {
            if (i > 0) {
                csv.append(SEPARATEUR);
            }
            csv.append(echapper(valeurs[i] == null ? "" : String.valueOf(valeurs[i])));
        }
        csv.append("\r\n");
    }

    private String echapper(String valeur) {
        String propre = valeur.replace("\"", "\"\"");
        return "\"" + propre + "\"";
    }

    private String nombre(BigDecimal valeur) {
        return valeur == null ? "" : valeur.setScale(2, java.math.RoundingMode.HALF_UP)
                .toPlainString().replace('.', ',');
    }

    public record CsvFile(String nom, String contenu) {
    }
}
