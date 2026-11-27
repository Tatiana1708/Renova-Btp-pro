package com.renova.gestion.sales;

import com.renova.gestion.common.BaseEntity;
import com.renova.gestion.party.Party;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "commercial_documents")
@Getter
@Setter
@NoArgsConstructor
public class CommercialDocument extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DocumentType type;

    @Column(length = 40)
    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DocumentStatus statut = DocumentStatus.BROUILLON;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id")
    private Party party;

    @Column(name = "date_document", nullable = false)
    private LocalDate dateDocument = LocalDate.now();

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxTva = BigDecimal.ZERO;

    @Column(name = "remise_globale", nullable = false, precision = 5, scale = 2)
    private BigDecimal remiseGlobale = BigDecimal.ZERO;

    @Column(name = "total_ht", nullable = false, precision = 16, scale = 2)
    private BigDecimal totalHt = BigDecimal.ZERO;

    @Column(name = "total_tva", nullable = false, precision = 16, scale = 2)
    private BigDecimal totalTva = BigDecimal.ZERO;

    @Column(name = "total_ttc", nullable = false, precision = 16, scale = 2)
    private BigDecimal totalTtc = BigDecimal.ZERO;

    @Column(length = 300)
    private String objet;

    @Column(name = "reference_externe", length = 120)
    private String referenceExterne;

    @Column(name = "validite_jours")
    private Integer validiteJours;

    @Column(name = "delai_estimation", length = 120)
    private String delaiEstimation;

    @Column(name = "modalites_paiement", length = 255)
    private String modalitesPaiement;

    @Column(name = "mode_paiement", length = 120)
    private String modePaiement;

    @Column(name = "reference_paiement", length = 120)
    private String referencePaiement;

    @Column(name = "lieu_livraison", length = 255)
    private String lieuLivraison;

    @Column(name = "date_souhaitee")
    private LocalDate dateSouhaitee;

    @Column(name = "conditions_livraison", length = 500)
    private String conditionsLivraison;

    @Column(length = 2000)
    private String notes;

    @Column(length = 1000)
    private String conditions;

    @Column(name = "motif_annulation", length = 500)
    private String motifAnnulation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private CommercialDocument parent;

    @Column(name = "cree_par", length = 180)
    private String creePar;

    @Column(name = "emis_le")
    private Instant emisLe;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("position ASC")
    private List<DocumentLine> lignes = new ArrayList<>();

    public void remplacerLignes(List<DocumentLine> nouvelles) {
        lignes.clear();
        nouvelles.forEach(this::ajouterLigne);
    }

    public void ajouterLigne(DocumentLine ligne) {
        ligne.setDocument(this);
        ligne.setPosition(lignes.size());
        lignes.add(ligne);
    }
}
