package com.renova.gestion.cash.dto;

import com.renova.gestion.cash.CashAccount;

import java.math.BigDecimal;

public record CashAccountResponse(
        Long id,
        String nom,
        String type,
        String typeLibelle,
        BigDecimal soldeInitial,
        BigDecimal solde,
        boolean actif
) {
    public static CashAccountResponse from(CashAccount account, BigDecimal solde) {
        return new CashAccountResponse(
                account.getId(),
                account.getNom(),
                account.getType().name(),
                account.getType().getLibelle(),
                account.getSoldeInitial(),
                solde,
                account.isActif());
    }
}
