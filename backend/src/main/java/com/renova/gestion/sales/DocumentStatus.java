package com.renova.gestion.sales;

public enum DocumentStatus {
    BROUILLON("Brouillon"),
    EMIS("Emis"),
    ACCEPTE("Accepte"),
    REFUSE("Refuse"),
    PARTIELLEMENT_PAYE("Partiellement paye"),
    PAYE("Paye"),
    ANNULE("Annule");

    private final String libelle;

    DocumentStatus(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
