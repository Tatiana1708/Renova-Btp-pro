package com.renova.gestion.settings;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "company_settings")
@Getter
@Setter
@NoArgsConstructor
public class CompanySettings {

    @Id
    private Long id = 1L;

    @Column(name = "nom_societe", nullable = false, length = 180)
    private String nomSociete = "RENOVA CONSULTING BTP S.A.U.";

    @Column(length = 200)
    private String slogan;

    @Column(length = 255)
    private String specialites;

    @Column(length = 40)
    private String whatsapp;

    @Column(length = 40)
    private String appel;

    @Column(name = "logo_data", columnDefinition = "TEXT")
    private String logoData;

    @Column(length = 255)
    private String adresse;

    @Column(length = 100)
    private String ville;

    @Column(length = 100)
    private String pays;

    @Column(length = 60)
    private String telephone;

    @Column(length = 180)
    private String email;

    @Column(name = "numero_contribuable", length = 60)
    private String numeroContribuable;

    @Column(nullable = false, length = 10)
    private String devise = "FCFA";

    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxTva = BigDecimal.ZERO;

    @Column(name = "mentions_legales", length = 1500)
    private String mentionsLegales;

    @Column(name = "conditions_paiement", length = 500)
    private String conditionsPaiement;

    @Column(name = "autoriser_stock_negatif", nullable = false)
    private boolean autoriserStockNegatif = false;

    @Column(name = "modifie_le")
    private Instant modifieLe;

    public static CompanySettings defaultInstance() {
        CompanySettings settings = new CompanySettings();
        settings.setNomSociete("RENOVA CONSULTING BTP");
        settings.setSlogan("Vision, expertise et innovation dans le BTP au Cameroun");
        settings.setSpecialites("Peinture • Étanchéité • Résine époxy • Décoration • Travaux BTP");
        settings.setWhatsapp("697 184 016");
        settings.setAppel("659 928 501");
        settings.setEmail("renovaplus237consulting@gmail.com");
        settings.setAdresse("Akwa");
        settings.setVille("Douala");
        settings.setPays("Cameroun");
        settings.setTelephone("+237 6 00 00 00 00");
        settings.setEmail("contact@renova-btp.com");
        settings.setMentionsLegales("Document non valable comme facture normalisee sans validation comptable.");
        settings.setConditionsPaiement("Paiement a reception. Merci de votre confiance.");
        return settings;
    }
}
