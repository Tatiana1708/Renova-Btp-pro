package com.renova.gestion.cash;

import com.renova.gestion.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "cash_accounts")
@Getter
@Setter
@NoArgsConstructor
public class CashAccount extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CashAccountType type;

    @Column(name = "solde_initial", nullable = false, precision = 16, scale = 2)
    private BigDecimal soldeInitial = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean actif = true;
}
