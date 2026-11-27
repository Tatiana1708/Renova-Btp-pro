package com.renova.gestion.sales;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.renova.gestion.common.ApiException;
import com.renova.gestion.common.MontantEnLettres;
import com.renova.gestion.settings.CompanySettings;
import com.renova.gestion.settings.SettingsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

/**
 * Reproduction des modeles RENOVA : en-tete societe, bandeau du document,
 * bloc client / societe, tableau des lignes, totaux, mentions et signatures.
 */
@Service
public class DocumentPdfService {

    private static final Color PRIMAIRE = new Color(0, 1, 121);
    private static final Color GRIS_CLAIR = new Color(243, 245, 244);
    private static final Color BORDURE = new Color(216, 222, 220);
    private static final Color GRIS = new Color(105, 115, 112);
    private static final Color TEXTE = new Color(33, 39, 37);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CommercialDocumentRepository repository;
    private final SettingsService settingsService;

    public DocumentPdfService(CommercialDocumentRepository repository, SettingsService settingsService) {
        this.repository = repository;
        this.settingsService = settingsService;
    }

    @Transactional(readOnly = true)
    public byte[] generer(Long id) {
        CommercialDocument doc = repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Document introuvable."));
        CompanySettings societe = settingsService.getEntity();
        BigDecimal paye = doc.getType() == DocumentType.RECU
                ? doc.getTotalTtc()
                : repository.montantPaye(doc.getId(), DocumentType.RECU, DocumentStatus.ANNULE);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document pdf = new Document(PageSize.A4, 38, 38, 34, 42);
            PdfWriter.getInstance(pdf, out);
            pdf.open();

            ajouterEntete(pdf, societe);
            ajouterBandeau(pdf, doc);
            ajouterIdentification(pdf, doc, societe);
            ajouterObjet(pdf, doc);
            ajouterTableau(pdf, doc, societe);
            ajouterTotaux(pdf, doc, societe);
            ajouterMentions(pdf, doc, paye, societe);
            ajouterSignatures(pdf, doc);
            ajouterPied(pdf, societe);

            pdf.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Impossible de generer le PDF du document.", ex);
        }
    }

    /* ------------------------------------------------------------------ en-tete */

    private void ajouterEntete(Document pdf, CompanySettings societe) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingAfter(8);

        PdfPCell cellule = new PdfPCell();
        cellule.setBorder(0);
        cellule.setPadding(0);
        cellule.setHorizontalAlignment(Element.ALIGN_CENTER);

        Image logo = logo(societe);
        if (logo != null) {
            logo.setAlignment(Element.ALIGN_CENTER);
            cellule.addElement(logo);
        }

        Paragraph nom = new Paragraph(texte(societe.getNomSociete(), "RENOVA CONSULTING BTP"),
                police(FontFactory.HELVETICA, 16, PRIMAIRE, Font.BOLD));
        nom.setAlignment(Element.ALIGN_CENTER);
        nom.setSpacingBefore(logo == null ? 0 : 6);
        cellule.addElement(nom);

        if (societe.getSlogan() != null) {
            cellule.addElement(centre(societe.getSlogan(), FontFactory.HELVETICA, 9, GRIS, Font.ITALIC));
        }
        if (societe.getSpecialites() != null) {
            cellule.addElement(centre(societe.getSpecialites(), FontFactory.HELVETICA, 8, GRIS, Font.NORMAL));
        }

        List<String> contacts = new ArrayList<>();
        if (societe.getWhatsapp() != null) {
            contacts.add("WhatsApp : " + societe.getWhatsapp());
        }
        if (societe.getAppel() != null) {
            contacts.add("Appel : " + societe.getAppel());
        } else if (societe.getTelephone() != null && societe.getWhatsapp() == null) {
            contacts.add("Tel : " + societe.getTelephone());
        }
        if (societe.getEmail() != null) {
            contacts.add(societe.getEmail());
        }
        if (!contacts.isEmpty()) {
            Paragraph contact = centre(String.join(" | ", contacts), FontFactory.HELVETICA, 8, TEXTE, Font.NORMAL);
            contact.setSpacingBefore(4);
            cellule.addElement(contact);
        }
        table.addCell(cellule);
        pdf.add(table);

        PdfPTable filet = new PdfPTable(1);
        filet.setWidthPercentage(100);
        filet.setSpacingAfter(10);
        PdfPCell trait = new PdfPCell(new Phrase(" ", police(FontFactory.HELVETICA, 1, PRIMAIRE, Font.NORMAL)));
        trait.setBorderWidth(0);
        trait.setBorderWidthBottom(1.2f);
        trait.setBorderColorBottom(PRIMAIRE);
        trait.setMinimumHeight(2);
        filet.addCell(trait);
        pdf.add(filet);
    }

    private void ajouterBandeau(Document pdf, CommercialDocument doc) {
        PdfPTable bandeau = new PdfPTable(new float[]{58, 42});
        bandeau.setWidthPercentage(100);
        bandeau.setSpacingAfter(10);

        PdfPCell gauche = new PdfPCell(new Phrase(doc.getType().getLibelle().toUpperCase(Locale.FRENCH),
                police(FontFactory.HELVETICA, 13, Color.WHITE, Font.BOLD)));
        gauche.setBackgroundColor(PRIMAIRE);
        gauche.setBorder(0);
        gauche.setPadding(8);
        gauche.setVerticalAlignment(Element.ALIGN_MIDDLE);
        bandeau.addCell(gauche);

        PdfPCell droite = new PdfPCell(new Phrase(
                doc.getNumero() == null ? "N\u00B0 (provisoire)" : "N\u00B0 " + doc.getNumero(),
                police(FontFactory.HELVETICA, 10, Color.WHITE, Font.BOLD)));
        droite.setBackgroundColor(PRIMAIRE);
        droite.setBorder(0);
        droite.setPadding(8);
        droite.setHorizontalAlignment(Element.ALIGN_RIGHT);
        droite.setVerticalAlignment(Element.ALIGN_MIDDLE);
        bandeau.addCell(droite);
        pdf.add(bandeau);
    }

    /* ------------------------------------------------- bloc client / societe */

    private void ajouterIdentification(Document pdf, CommercialDocument doc, CompanySettings societe) {
        PdfPTable table = new PdfPTable(new float[]{50, 50});
        table.setWidthPercentage(100);
        table.setSpacingAfter(10);

        String enteteTiers = doc.getType() == DocumentType.BON_COMMANDE
                ? "FOURNISSEUR / PRESTATAIRE"
                : "CLIENT / DESTINATAIRE";
        table.addCell(celluleEntete(enteteTiers));
        table.addCell(celluleEntete(texte(societe.getNomSociete(), "RENOVA CONSULTING BTP")));

        String nom = doc.getParty() == null ? "—" : valeur(doc.getParty().getNom());
        String telephone = doc.getParty() == null ? "—" : valeur(doc.getParty().getTelephone());
        String adresse = doc.getParty() == null ? "—" : adresseTiers(doc.getParty());

        table.addCell(celluleInfo("Nom / Entreprise : " + nom));
        table.addCell(celluleInfo("N\u00B0 document : "
                + (doc.getNumero() == null ? "provisoire" : doc.getNumero())));

        table.addCell(celluleInfo("Telephone : " + telephone));
        table.addCell(celluleInfo("Date : " + date(doc.getDateDocument())));

        table.addCell(celluleInfo("Adresse : " + adresse));
        table.addCell(celluleInfo("Validite / echeance : " + echeance(doc)));
        pdf.add(table);
    }

    private void ajouterObjet(Document pdf, CommercialDocument doc) {
        String libelle = switch (doc.getType()) {
            case BON_COMMANDE -> "Objet de la commande";
            case FACTURE -> "Objet / Reference du devis ou commande";
            case DEVIS -> "Objet / Designation des travaux";
            case RECU -> "Objet";
        };
        StringBuilder valeur = new StringBuilder();
        if (doc.getObjet() != null) {
            valeur.append(doc.getObjet());
        }
        if (doc.getReferenceExterne() != null) {
            if (valeur.length() > 0) {
                valeur.append(" — ");
            }
            valeur.append("Ref. ").append(doc.getReferenceExterne());
        }
        Paragraph objet = new Paragraph();
        objet.setSpacingAfter(8);
        objet.add(new Phrase(libelle + " : ", police(FontFactory.HELVETICA, 9, TEXTE, Font.BOLD)));
        objet.add(new Phrase(valeur.length() == 0 ? "—" : valeur.toString(),
                police(FontFactory.HELVETICA, 9, TEXTE, Font.NORMAL)));
        pdf.add(objet);
    }

    /* ---------------------------------------------------------- lignes / totaux */

    private void ajouterTableau(Document pdf, CommercialDocument doc, CompanySettings societe) {
        String devise = devise(societe);
        PdfPTable table = new PdfPTable(new float[]{6, 40, 11, 10, 16, 17});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        table.setSpacingAfter(8);

        String colonneDesignation = doc.getType() == DocumentType.BON_COMMANDE
                ? "Produit / prestation" : "Designation / description";
        String colonneMontant = doc.getType() == DocumentType.BON_COMMANDE
                ? "Total (" + devise + ")" : "Montant (" + devise + ")";
        String[] entetes = {
                "N\u00B0", colonneDesignation, "Unite", "Qte",
                "Prix unitaire (" + devise + ")", colonneMontant
        };
        for (int i = 0; i < entetes.length; i++) {
            PdfPCell cellule = new PdfPCell(new Phrase(entetes[i],
                    police(FontFactory.HELVETICA, 7.5f, Color.WHITE, Font.BOLD)));
            cellule.setBackgroundColor(PRIMAIRE);
            cellule.setPadding(5);
            cellule.setBorderColor(BORDURE);
            cellule.setHorizontalAlignment(i < 2 ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
            table.addCell(cellule);
        }

        boolean alterne = false;
        int numero = 1;
        for (DocumentLine ligne : doc.getLignes()) {
            Color fond = alterne ? GRIS_CLAIR : Color.WHITE;
            Paragraph designation = new Paragraph(ligne.getDesignation(),
                    police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.NORMAL));
            if (ligne.getRemise() != null && ligne.getRemise().compareTo(BigDecimal.ZERO) > 0) {
                Paragraph remise = new Paragraph("Remise " + quantite(ligne.getRemise()) + " %",
                        police(FontFactory.HELVETICA, 7, GRIS, Font.ITALIC));
                designation.add(remise);
            }
            table.addCell(cellule(new Paragraph(String.valueOf(numero++),
                    police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.NORMAL)), fond, Element.ALIGN_CENTER));
            table.addCell(cellule(designation, fond, Element.ALIGN_LEFT));
            table.addCell(cellule(new Paragraph(valeur(ligne.getUnite()),
                    police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.NORMAL)), fond, Element.ALIGN_CENTER));
            table.addCell(cellule(new Paragraph(quantite(ligne.getQuantite()),
                    police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.NORMAL)), fond, Element.ALIGN_RIGHT));
            table.addCell(cellule(new Paragraph(montant(ligne.getPrixUnitaire()),
                    police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.NORMAL)), fond, Element.ALIGN_RIGHT));
            table.addCell(cellule(new Paragraph(montant(ligne.getTotalLigne()),
                    police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.BOLD)), fond, Element.ALIGN_RIGHT));
            alterne = !alterne;
        }
        pdf.add(table);
    }

    private void ajouterTotaux(Document pdf, CommercialDocument doc, CompanySettings societe) {
        String devise = devise(societe);
        BigDecimal sousTotal = doc.getLignes().stream()
                .map(DocumentLine::getTotalLigne)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remise = sousTotal.subtract(doc.getTotalHt());

        PdfPTable conteneur = new PdfPTable(new float[]{45, 55});
        conteneur.setWidthPercentage(100);
        conteneur.setSpacingAfter(8);

        PdfPCell vide = new PdfPCell(new Phrase(" "));
        vide.setBorder(0);
        conteneur.addCell(vide);

        PdfPTable valeurs = new PdfPTable(new float[]{56, 44});
        valeurs.setWidthPercentage(100);
        ligneTotal(valeurs, "Sous-total (" + devise + ")", montant(sousTotal), false);
        ligneTotal(valeurs, "Remise (" + devise + ")", montant(remise), false);
        ligneTotal(valeurs, "Taxes / autres (" + devise + ")", montant(doc.getTotalTva()), false);
        ligneTotal(valeurs, libelleTotal(doc.getType()), montant(doc.getTotalTtc()), true);

        PdfPCell cellule = new PdfPCell(valeurs);
        cellule.setBorder(0);
        cellule.setPadding(0);
        conteneur.addCell(cellule);
        pdf.add(conteneur);
    }

    private String libelleTotal(DocumentType type) {
        return switch (type) {
            case DEVIS -> "TOTAL TTC";
            case FACTURE -> "NET A PAYER";
            case BON_COMMANDE -> "TOTAL COMMANDE";
            case RECU -> "TOTAL ENCAISSE";
        };
    }

    /* ------------------------------------------------------ mentions / signatures */

    private void ajouterMentions(Document pdf, CommercialDocument doc, BigDecimal paye, CompanySettings societe) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingAfter(4);

        PdfPCell cellule = new PdfPCell();
        cellule.setBorder(0);
        cellule.setPadding(0);

        switch (doc.getType()) {
            case DEVIS -> {
                cellule.addElement(mention("Validite du devis",
                        doc.getValiditeJours() == null ? "—" : doc.getValiditeJours() + " jours"));
                if (doc.getDelaiEstimation() != null) {
                    cellule.addElement(mention("Delai estimatif", doc.getDelaiEstimation()));
                }
                if (doc.getModalitesPaiement() != null) {
                    cellule.addElement(mention("Modalites de paiement", doc.getModalitesPaiement()));
                }
                cellule.addElement(mention("Arrete le present devis a la somme de",
                        MontantEnLettres.enLettres(doc.getTotalTtc(), devise(societe))));
            }
            case FACTURE -> {
                if (doc.getModePaiement() != null) {
                    cellule.addElement(mention("Mode de paiement", doc.getModePaiement()));
                }
                if (doc.getReferencePaiement() != null) {
                    cellule.addElement(mention("Reference paiement", doc.getReferencePaiement()));
                }
                cellule.addElement(statutFacture(doc, paye));
                cellule.addElement(mention("Montant en lettres",
                        MontantEnLettres.enLettres(doc.getTotalTtc(), devise(societe))));
            }
            case BON_COMMANDE -> {
                cellule.addElement(mention("Lieu de livraison / execution",
                        valeur(doc.getLieuLivraison())));
                cellule.addElement(mention("Date souhaitee", date(doc.getDateSouhaitee())));
                cellule.addElement(mention("Conditions de livraison", valeur(doc.getConditionsLivraison())));
            }
            case RECU -> {
                if (doc.getModePaiement() != null) {
                    cellule.addElement(mention("Mode de paiement", doc.getModePaiement()));
                }
                cellule.addElement(mention("Arrete le present recu a la somme de",
                        MontantEnLettres.enLettres(doc.getTotalTtc(), devise(societe))));
            }
        }

        String libelleConditions = doc.getType() == DocumentType.BON_COMMANDE
                ? "Conditions / remarques" : "Conditions / observations";
        StringBuilder conditions = new StringBuilder();
        if (doc.getConditions() != null) {
            conditions.append(doc.getConditions());
        }
        if (doc.getNotes() != null) {
            if (conditions.length() > 0) {
                conditions.append(" — ");
            }
            conditions.append(doc.getNotes());
        }
        if (conditions.length() > 0) {
            cellule.addElement(mention(libelleConditions, conditions.toString()));
        }

        table.addCell(cellule);
        pdf.add(table);
    }

    private Paragraph statutFacture(CommercialDocument doc, BigDecimal paye) {
        Paragraph statut = new Paragraph();
        statut.setSpacingAfter(3);
        if (doc.getStatut() == DocumentStatus.BROUILLON) {
            statut.add(new Phrase("Statut : ", police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.BOLD)));
            statut.add(new Phrase("Brouillon", police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.NORMAL)));
            return statut;
        }
        boolean payee = doc.getStatut() == DocumentStatus.PAYE;
        boolean partielle = doc.getStatut() == DocumentStatus.PARTIELLEMENT_PAYE;
        boolean attente = !payee && !partielle;

        statut.add(new Phrase("Statut : ", police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.BOLD)));
        statut.add(new Phrase(puce(payee) + " Payee    " + puce(partielle) + " Partiellement payee    "
                + puce(attente) + " En attente", police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.NORMAL)));
        if (paye != null && paye.compareTo(BigDecimal.ZERO) > 0) {
            statut.add(new Phrase("    (regle : " + montant(paye) + ")",
                    police(FontFactory.HELVETICA, 8, GRIS, Font.NORMAL)));
        }
        return statut;
    }

    private String puce(boolean coche) {
        return coche ? "[X]" : "[ ]";
    }

    private Paragraph mention(String libelle, String valeur) {
        Paragraph paragraph = new Paragraph();
        paragraph.setSpacingAfter(3);
        paragraph.add(new Phrase(libelle + " : ", police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.BOLD)));
        paragraph.add(new Phrase(valeur, police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.NORMAL)));
        return paragraph;
    }

    private void ajouterSignatures(Document pdf, CommercialDocument doc) {
        String gauche;
        String droite;
        switch (doc.getType()) {
            case DEVIS -> {
                gauche = "Pour RENOVA CONSULTING BTP";
                droite = "Bon pour accord du client";
            }
            case FACTURE -> {
                gauche = "Etablie par RENOVA CONSULTING BTP";
                droite = "Recu par le client";
            }
            case BON_COMMANDE -> {
                gauche = "Emis par RENOVA CONSULTING BTP";
                droite = "Confirmation du fournisseur";
            }
            default -> {
                gauche = "Etabli par RENOVA CONSULTING BTP";
                droite = "Le client";
            }
        }
        PdfPTable table = new PdfPTable(new float[]{50, 50});
        table.setWidthPercentage(100);
        table.setSpacingBefore(14);
        table.setHeaderRows(1);
        table.addCell(celluleEntete(gauche));
        table.addCell(celluleEntete(droite));
        table.addCell(celluleSignature("Nom, signature et cachet"));
        table.addCell(celluleSignature(doc.getType() == DocumentType.BON_COMMANDE
                ? "Nom, date et signature du fournisseur" : "Nom, date et signature"));
        pdf.add(table);
    }

    private void ajouterPied(Document pdf, CompanySettings societe) {
        List<String> lignes = new ArrayList<>();
        if (societe.getAdresse() != null || societe.getVille() != null) {
            StringBuilder adresse = new StringBuilder();
            if (societe.getAdresse() != null) {
                adresse.append(societe.getAdresse());
            }
            if (societe.getVille() != null) {
                adresse.append(adresse.length() > 0 ? ", " : "").append(societe.getVille());
            }
            if (societe.getPays() != null) {
                adresse.append(", ").append(societe.getPays());
            }
            lignes.add(adresse.toString());
        }
        if (societe.getNumeroContribuable() != null) {
            lignes.add("NIU : " + societe.getNumeroContribuable());
        }

        Paragraph pied = new Paragraph();
        pied.setSpacingBefore(16);
        if (!lignes.isEmpty()) {
            pied.add(new Phrase(String.join(" | ", lignes) + "\n",
                    police(FontFactory.HELVETICA, 7.5f, GRIS, Font.NORMAL)));
        }
        if (societe.getMentionsLegales() != null) {
            pied.add(new Phrase(societe.getMentionsLegales() + "\n",
                    police(FontFactory.HELVETICA, 7.5f, GRIS, Font.ITALIC)));
        }
        pied.add(new Phrase("Devise : " + devise(societe) + "  -  Document genere par RENOVA GESTION PRO",
                police(FontFactory.HELVETICA, 7.5f, GRIS, Font.NORMAL)));
        pdf.add(pied);
    }

    /* --------------------------------------------------------------- utilitaires */

    private Image logo(CompanySettings societe) {
        Image image = logoPersonnalise(societe.getLogoData());
        if (image == null) {
            image = logoParDefaut();
        }
        if (image == null) {
            return null;
        }
        image.scaleToFit(150, 52);
        return image;
    }

    private Image logoPersonnalise(String data) {
        if (data == null || data.isBlank()) {
            return null;
        }
        try {
            int virgule = data.indexOf(',');
            String base64 = virgule >= 0 ? data.substring(virgule + 1) : data;
            return Image.getInstance(Base64.getDecoder().decode(base64));
        } catch (Exception ex) {
            return null;
        }
    }

    /** Logo RENOVA livre avec l'application, utilise tant qu'aucun logo n'est televerse. */
    private Image logoParDefaut() {
        try (InputStream flux = getClass().getResourceAsStream("/logo-renova.png")) {
            return flux == null ? null : Image.getInstance(flux.readAllBytes());
        } catch (Exception ex) {
            return null;
        }
    }

    private String echeance(CommercialDocument doc) {
        if (doc.getType() == DocumentType.BON_COMMANDE && doc.getDateSouhaitee() != null) {
            return date(doc.getDateSouhaitee());
        }
        if (doc.getDateEcheance() != null) {
            return date(doc.getDateEcheance());
        }
        if (doc.getType() == DocumentType.RECU && doc.getParent() != null) {
            return doc.getParent().getNumero();
        }
        return "—";
    }

    private String adresseTiers(com.renova.gestion.party.Party party) {
        StringBuilder adresse = new StringBuilder();
        if (party.getAdresse() != null) {
            adresse.append(party.getAdresse());
        }
        if (party.getVille() != null) {
            adresse.append(adresse.length() > 0 ? ", " : "").append(party.getVille());
        }
        return adresse.length() == 0 ? "—" : adresse.toString();
    }

    private void ligneTotal(PdfPTable table, String libelle, String valeur, boolean accent) {
        Font police = accent
                ? police(FontFactory.HELVETICA, 9.5f, PRIMAIRE, Font.BOLD)
                : police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.NORMAL);
        PdfPCell gauche = new PdfPCell(new Paragraph(libelle, police));
        gauche.setBorderColor(BORDURE);
        gauche.setPadding(4);
        PdfPCell droite = new PdfPCell(new Paragraph(valeur, police));
        droite.setBorderColor(BORDURE);
        droite.setPadding(4);
        droite.setHorizontalAlignment(Element.ALIGN_RIGHT);
        if (accent) {
            gauche.setBackgroundColor(GRIS_CLAIR);
            droite.setBackgroundColor(GRIS_CLAIR);
        }
        table.addCell(gauche);
        table.addCell(droite);
    }

    private PdfPCell celluleEntete(String texte) {
        Paragraph paragraph = new Paragraph(texte, police(FontFactory.HELVETICA, 7.5f, PRIMAIRE, Font.BOLD));
        PdfPCell cellule = new PdfPCell(paragraph);
        cellule.setBackgroundColor(GRIS_CLAIR);
        cellule.setBorderColor(BORDURE);
        cellule.setPadding(5);
        return cellule;
    }

    private PdfPCell celluleInfo(String texte) {
        PdfPCell cellule = new PdfPCell(new Paragraph(texte, police(FontFactory.HELVETICA, 8.5f, TEXTE, Font.NORMAL)));
        cellule.setBorderColor(BORDURE);
        cellule.setPadding(5);
        cellule.setMinimumHeight(20);
        return cellule;
    }

    private PdfPCell celluleSignature(String texte) {
        PdfPCell cellule = new PdfPCell(new Paragraph(texte, police(FontFactory.HELVETICA, 7.5f, GRIS, Font.NORMAL)));
        cellule.setBorderColor(BORDURE);
        cellule.setPadding(6);
        cellule.setMinimumHeight(58);
        cellule.setVerticalAlignment(Element.ALIGN_TOP);
        return cellule;
    }

    private PdfPCell cellule(Paragraph contenu, Color fond, int alignement) {
        PdfPCell cellule = new PdfPCell(contenu);
        cellule.setBackgroundColor(fond);
        cellule.setPadding(5);
        cellule.setBorderColor(BORDURE);
        cellule.setHorizontalAlignment(alignement);
        return cellule;
    }

    private Paragraph centre(String texte, String famille, float taille, Color couleur, int style) {
        Paragraph paragraph = new Paragraph(texte, police(famille, taille, couleur, style));
        paragraph.setAlignment(Element.ALIGN_CENTER);
        paragraph.setSpacingBefore(1);
        return paragraph;
    }

    private Font police(String famille, float taille, Color couleur, int style) {
        return FontFactory.getFont(famille, taille, style, couleur);
    }

    private String devise(CompanySettings societe) {
        return texte(societe.getDevise(), "FCFA");
    }

    private String date(java.time.LocalDate valeur) {
        return valeur == null ? "—" : valeur.format(DATE);
    }

    private String valeur(String texte) {
        return texte == null || texte.isBlank() ? "—" : texte;
    }

    private String texte(String valeur, String defaut) {
        return valeur == null || valeur.isBlank() ? defaut : valeur;
    }

    private String quantite(BigDecimal valeur) {
        return valeur == null ? "—" : valeur.stripTrailingZeros().toPlainString();
    }

    private String montant(BigDecimal valeur) {
        BigDecimal arrondi = valeur == null ? BigDecimal.ZERO : valeur.setScale(2, RoundingMode.HALF_UP);
        String formatte = String.format(Locale.US, "%,.2f", arrondi);
        return formatte.replace(",", "\u00A0").replace(".", ",");
    }
}
