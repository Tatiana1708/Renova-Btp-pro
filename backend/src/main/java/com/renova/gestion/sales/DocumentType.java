package com.renova.gestion.sales;

public enum DocumentType {
    DEVIS("DEV", "Devis"),
    FACTURE("FAC", "Facture"),
    RECU("REC", "Recu"),
    BON_COMMANDE("BC", "Bon de commande");

    private final String prefixe;
    private final String libelle;

    DocumentType(String prefixe, String libelle) {
        this.prefixe = prefixe;
        this.libelle = libelle;
    }

    public String getPrefixe() {
        return prefixe;
    }

    public String getLibelle() {
        return libelle;
    }
}
