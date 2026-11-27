package com.renova.gestion.catalog;

import com.renova.gestion.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "articles")
@Getter
@Setter
@NoArgsConstructor
public class Article extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String reference;

    @Column(nullable = false, length = 200)
    private String designation;

    @Column(nullable = false, length = 30)
    private String unite = "U";

    @Column(length = 80)
    private String categorie;

    @Column(name = "prix_unitaire", nullable = false, precision = 14, scale = 2)
    private BigDecimal prixUnitaire = BigDecimal.ZERO;

    @Column(name = "prix_achat", precision = 14, scale = 2)
    private BigDecimal prixAchat;

    @Column(name = "seuil_stock", nullable = false, precision = 14, scale = 3)
    private BigDecimal seuilStock = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean actif = true;
}
