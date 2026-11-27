package com.renova.gestion.bootstrap;

import com.renova.gestion.cash.CashAccount;
import com.renova.gestion.cash.CashAccountRepository;
import com.renova.gestion.cash.CashAccountType;
import com.renova.gestion.cash.CashMovement;
import com.renova.gestion.cash.CashMovementRepository;
import com.renova.gestion.cash.CashMovementType;
import com.renova.gestion.catalog.Article;
import com.renova.gestion.catalog.ArticleRepository;
import com.renova.gestion.catalog.StockMovement;
import com.renova.gestion.catalog.StockMovementRepository;
import com.renova.gestion.catalog.StockMovementType;
import com.renova.gestion.config.AppProperties;
import com.renova.gestion.party.Party;
import com.renova.gestion.party.PartyRepository;
import com.renova.gestion.party.PartyType;
import com.renova.gestion.sales.DocumentService;
import com.renova.gestion.sales.DocumentType;
import com.renova.gestion.sales.dto.DocumentLineRequest;
import com.renova.gestion.sales.dto.DocumentRequest;
import com.renova.gestion.sales.dto.DocumentResponse;
import com.renova.gestion.sales.dto.PaymentRequest;
import com.renova.gestion.settings.CompanySettings;
import com.renova.gestion.settings.CompanySettingsRepository;
import com.renova.gestion.user.Role;
import com.renova.gestion.user.User;
import com.renova.gestion.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CompanySettingsRepository settingsRepository;
    private final PartyRepository partyRepository;
    private final ArticleRepository articleRepository;
    private final StockMovementRepository stockMovementRepository;
    private final CashAccountRepository cashAccountRepository;
    private final CashMovementRepository cashMovementRepository;
    private final DocumentService documentService;
    private final AppProperties appProperties;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder,
                      CompanySettingsRepository settingsRepository, PartyRepository partyRepository,
                      ArticleRepository articleRepository, StockMovementRepository stockMovementRepository,
                      CashAccountRepository cashAccountRepository, CashMovementRepository cashMovementRepository,
                      DocumentService documentService, AppProperties appProperties) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.settingsRepository = settingsRepository;
        this.partyRepository = partyRepository;
        this.articleRepository = articleRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.cashAccountRepository = cashAccountRepository;
        this.cashMovementRepository = cashMovementRepository;
        this.documentService = documentService;
        this.appProperties = appProperties;
    }

    @Override
    public void run(ApplicationArguments args) {
        User admin = creerUtilisateurs();
        creerParametres();

        if (!appProperties.isSeedDemoData() || partyRepository.count() > 0) {
            return;
        }
        try {
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    admin.getEmail(), null,
                    List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            creerDonneesDemo(admin);
            log.info("Jeu de demonstration RENOVA GESTION PRO cree.");
        } catch (RuntimeException ex) {
            log.warn("Impossible de creer le jeu de demonstration: {}", ex.getMessage(), ex);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private User creerUtilisateurs() {
        AppProperties.Bootstrap bootstrap = appProperties.getBootstrap();
        User admin = creerCompte(bootstrap.getAdminNom(), bootstrap.getAdminEmail(),
                bootstrap.getAdminPassword(), Role.ADMIN);
        creerCompte(bootstrap.getEmployeNom(), bootstrap.getEmployeEmail(),
                bootstrap.getEmployePassword(), Role.EMPLOYE);
        return admin;
    }

    private User creerCompte(String nom, String email, String motDePasse, Role role) {
        return userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            User user = new User();
            user.setNom(nom);
            user.setEmail(email.toLowerCase());
            user.setMotDePasse(passwordEncoder.encode(motDePasse));
            user.setRole(role);
            user.setActif(true);
            userRepository.save(user);
            log.info("Compte {} cree pour {}", role, email);
            return user;
        });
    }

    private void creerParametres() {
        if (settingsRepository.count() == 0) {
            settingsRepository.save(CompanySettings.defaultInstance());
        }
    }

    private void creerDonneesDemo(User admin) {
        CashAccount caisse = creerCompte("Caisse showroom", CashAccountType.CAISSE, "250000");
        CashAccount banque = creerCompte("Banque Afriland First", CashAccountType.BANQUE, "1500000");

        Party showroom = creerTiers("CLI-0001", PartyType.CLIENT, "Showroom Douala",
                "Mme Ngo", "+237 6 55 12 34 56", "showroom@douala.cm", "Akwa", "Douala");
        Party mbarga = creerTiers("CLI-0002", PartyType.CLIENT, "Ets Mbarga et Fils",
                "M. Mbarga", "+237 6 77 45 21 09", "mbarga@ets.cm", "Bonapriso", "Douala");
        Party sci = creerTiers("CLI-0003", PartyType.CLIENT, "SCI Les Palmiers",
                "M. Fotso", "+237 6 90 33 78 12", "contact@sci-palmiers.cm", "Bastos", "Yaounde");
        creerTiers("CLI-0004", PartyType.CLIENT, "Particulier Ngo Bell",
                "M. Ngo Bell", "+237 6 99 11 22 33", null, "Makepe", "Douala");

        Party cimlittoral = creerTiers("FOU-0001", PartyType.FOURNISSEUR, "Cimenteries du Littoral",
                "Service commercial", "+237 2 33 42 10 00", "ventes@cimlittoral.cm", "Zone industrielle", "Douala");
        creerTiers("FOU-0002", PartyType.FOURNISSEUR, "Quincaillerie Akwa",
                "M. Tchoumi", "+237 6 78 90 12 34", "akwa@quincaillerie.cm", "Akwa", "Douala");

        Article ciment = creerArticle("CIM-50", "Ciment Portland 50 kg", "sac", "Materiaux",
                "5500", "4800", "20", "120", admin);
        Article peinture = creerArticle("PEI-20", "Peinture acrylique blanche 20 L", "seau", "Peinture",
                "42000", "33000", "5", "18", admin);
        Article resine = creerArticle("RES-05", "Resine epoxy bi-composant 5 kg", "kit", "Resine",
                "65000", "48000", "3", "6", admin);
        creerArticle("CAR-60", "Carrelage gres 60x60", "m2", "Materiaux",
                "8500", "6200", "30", "20", admin);
        creerArticle("ETA-10", "Etancheite bitume 10 kg", "rouleau", "Etancheite",
                "38000", "27000", "6", "12", admin);
        creerArticle("PRO-AL", "Profile aluminium 3 m", "barre", "Menuiserie",
                "12000", "8500", "10", "8", admin);

        DocumentResponse devis1 = documentService.creer(new DocumentRequest(
                DocumentType.DEVIS, mbarga.getId(), LocalDate.now().minusDays(12),
                LocalDate.now().plusDays(18), null, new BigDecimal("5"),
                "Fourniture de ciment et peinture pour chantier Bonapriso", null, 30,
                "3 semaines", "Acompte 50% a la commande, solde a la livraison",
                null, null, "Chantier Bonapriso, Douala", null, null,
                "Livraison sur chantier a Bonapriso.", "Validite du devis : 30 jours.",
                List.of(new DocumentLineRequest(ciment.getId(), null, null, new BigDecimal("20"), null, null),
                        new DocumentLineRequest(peinture.getId(), null, null, new BigDecimal("3"), null, null))));
        documentService.emettre(devis1.id());

        DocumentResponse facture = documentService.convertirEnFacture(devis1.id());
        documentService.emettre(facture.id());
        BigDecimal acompte = facture.totalTtc().multiply(new BigDecimal("0.5"))
                .setScale(0, RoundingMode.HALF_UP);
        documentService.enregistrerPaiement(facture.id(), new PaymentRequest(acompte, caisse.getId(),
                LocalDate.now().minusDays(2), "Especes", "Acompte 50%"));

        DocumentResponse devis2 = documentService.creer(new DocumentRequest(
                DocumentType.DEVIS, sci.getId(), LocalDate.now().minusDays(5),
                LocalDate.now().plusDays(25), null, BigDecimal.ZERO,
                "Traitement resine epoxy de la terrasse", null, 30,
                "1 semaine", "Paiement a la commande", null, null,
                "Terrasse immeuble SCI Akwa", null, null,
                "Fourniture et pose carrelage terrasse.", null,
                List.of(new DocumentLineRequest(resine.getId(), null, null, new BigDecimal("2"), null, null))));
        documentService.emettre(devis2.id());

        DocumentResponse factureDirecte = documentService.creer(new DocumentRequest(
                DocumentType.FACTURE, showroom.getId(), LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(29), null, BigDecimal.ZERO,
                "Fourniture peinture et resine pour le showroom", null, null,
                null, "Paiement a 30 jours", null, null, null, null, null,
                null, null,
                List.of(new DocumentLineRequest(peinture.getId(), null, null, new BigDecimal("2"), null, null),
                        new DocumentLineRequest(resine.getId(), null, null, new BigDecimal("1"), null, null))));
        documentService.emettre(factureDirecte.id());

        DocumentResponse bon = documentService.creer(new DocumentRequest(
                DocumentType.BON_COMMANDE, cimlittoral.getId(), LocalDate.now(), LocalDate.now().plusDays(10),
                null, BigDecimal.ZERO,
                "Reapprovisionnement ciment Portland 50 kg", null, null, null, null,
                null, null, "Depot du showroom, Douala", LocalDate.now().plusDays(5),
                "Livraison franco de port",
                "Reapprovisionnement ciment.", "Livraison sur le site du showroom.",
                List.of(new DocumentLineRequest(ciment.getId(), null, null, new BigDecimal("200"),
                        new BigDecimal("4800"), null))));
        documentService.emettre(bon.id());

        creerMouvementCaisse(banque, CashMovementType.DEPENSE, new BigDecimal("150000"),
                "Loyer", "Loyer showroom du mois", "LT-2026-11", admin.getEmail());
        creerMouvementCaisse(caisse, CashMovementType.DEPENSE, new BigDecimal("45000"),
                "Fournitures", "Achat petit outillage", null, admin.getEmail());
        creerMouvementCaisse(caisse, CashMovementType.RECETTE, new BigDecimal("75000"),
                "Vente comptoir", "Encaissement vente directe", "VT-0032", admin.getEmail());
    }

    private CashAccount creerCompte(String nom, CashAccountType type, String soldeInitial) {
        CashAccount account = new CashAccount();
        account.setNom(nom);
        account.setType(type);
        account.setSoldeInitial(new BigDecimal(soldeInitial));
        account.setActif(true);
        return cashAccountRepository.save(account);
    }

    private Party creerTiers(String code, PartyType type, String nom, String contact, String telephone,
                             String email, String adresse, String ville) {
        Party party = new Party();
        party.setCode(code);
        party.setType(type);
        party.setNom(nom);
        party.setPersonneContact(contact);
        party.setTelephone(telephone);
        party.setEmail(email);
        party.setAdresse(adresse);
        party.setVille(ville);
        party.setPays("Cameroun");
        party.setActif(true);
        return partyRepository.save(party);
    }

    private Article creerArticle(String reference, String designation, String unite, String categorie,
                                 String prix, String prixAchat, String seuil, String stock,
                                 User admin) {
        Article article = new Article();
        article.setReference(reference);
        article.setDesignation(designation);
        article.setUnite(unite);
        article.setCategorie(categorie);
        article.setPrixUnitaire(new BigDecimal(prix));
        article.setPrixAchat(new BigDecimal(prixAchat));
        article.setSeuilStock(new BigDecimal(seuil));
        article.setActif(true);
        articleRepository.save(article);

        StockMovement movement = new StockMovement();
        movement.setArticle(article);
        movement.setType(StockMovementType.ENTREE);
        movement.setQuantite(new BigDecimal(stock));
        movement.setMotif("Stock initial");
        movement.setDateMouvement(LocalDate.now().minusDays(20));
        movement.setUtilisateurEmail(admin.getEmail());
        movement.setCreeLe(Instant.now());
        stockMovementRepository.save(movement);
        return article;
    }

    private void creerMouvementCaisse(CashAccount account, CashMovementType type, BigDecimal montant,
                                      String categorie, String motif, String piece, String email) {
        CashMovement movement = new CashMovement();
        movement.setAccount(account);
        movement.setType(type);
        movement.setMontant(montant);
        movement.setDateMouvement(LocalDate.now().minusDays(3));
        movement.setCategorie(categorie);
        movement.setMotif(motif);
        movement.setPieceReference(piece);
        movement.setUtilisateurEmail(email);
        cashMovementRepository.save(movement);
    }
}
