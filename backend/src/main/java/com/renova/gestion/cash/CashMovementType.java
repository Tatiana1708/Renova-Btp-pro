package com.renova.gestion.cash;

public enum CashMovementType {
    RECETTE("Recette"),
    DEPENSE("Depense");

    private final String libelle;

    CashMovementType(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
