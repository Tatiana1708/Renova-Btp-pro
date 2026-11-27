package com.renova.gestion.cash;

public enum CashAccountType {
    CAISSE("Caisse"),
    BANQUE("Banque");

    private final String libelle;

    CashAccountType(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
