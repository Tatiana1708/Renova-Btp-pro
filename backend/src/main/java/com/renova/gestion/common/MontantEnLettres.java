package com.renova.gestion.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Conversion d'un montant en toutes lettres, utilisee par les modeles de documents
 * ("Arrete le present devis a la somme de...", "Montant en lettres").
 */
public final class MontantEnLettres {

    private static final String[] UNITES = {
            "zéro", "un", "deux", "trois", "quatre", "cinq", "six", "sept", "huit",
            "neuf", "dix", "onze", "douze", "treize", "quatorze", "quinze", "seize"
    };

    private static final String[] DIZAINES = {
            "", "", "vingt", "trente", "quarante", "cinquante", "soixante"
    };

    private MontantEnLettres() {
    }

    /** Exemple : 1 250 000,50 en FCFA -> "un million deux cent cinquante mille francs CFA et cinquante centimes". */
    public static String enLettres(BigDecimal montant, String devise) {
        BigDecimal valeur = montant == null ? BigDecimal.ZERO : montant;
        BigDecimal absolu = valeur.setScale(2, RoundingMode.HALF_UP).abs();
        long entier = absolu.longValue();
        int centimes = absolu.subtract(BigDecimal.valueOf(entier)).movePointRight(2).intValue();

        StringBuilder texte = new StringBuilder();
        if (valeur.signum() < 0) {
            texte.append("moins ");
        }
        texte.append(nombre(entier)).append(' ').append(uniteMonetaire(devise, entier));
        if (centimes > 0) {
            texte.append(" et ").append(nombre(centimes)).append(centimes > 1 ? " centimes" : " centime");
        }
        return texte.toString();
    }

    private static String uniteMonetaire(String devise, long entier) {
        String code = devise == null || devise.isBlank() ? "FCFA" : devise.trim();
        if ("FCFA".equalsIgnoreCase(code)) {
            return entier == 1 ? "franc CFA" : "francs CFA";
        }
        return code;
    }

    private static String nombre(long valeur) {
        if (valeur == 0) {
            return "zéro";
        }
        if (valeur < 1000) {
            return centaines(valeur);
        }
        StringBuilder texte = new StringBuilder();
        long milliards = valeur / 1_000_000_000L;
        long millions = (valeur % 1_000_000_000L) / 1_000_000L;
        long milliers = (valeur % 1_000_000L) / 1000L;
        long reste = valeur % 1000L;

        if (milliards > 0) {
            texte.append(milliards == 1 ? "un milliard" : nombre(milliards) + " milliards").append(' ');
        }
        if (millions > 0) {
            texte.append(millions == 1 ? "un million" : nombre(millions) + " millions").append(' ');
        }
        if (milliers > 0) {
            texte.append(milliers == 1 ? "mille" : nombre(milliers) + " mille").append(' ');
        }
        if (reste > 0) {
            texte.append(centaines(reste));
        }
        return texte.toString().trim();
    }

    private static String centaines(long valeur) {
        long centaines = valeur / 100;
        long reste = valeur % 100;
        StringBuilder texte = new StringBuilder();
        if (centaines > 0) {
            texte.append(centaines == 1 ? "cent" : UNITES[(int) centaines] + " cent");
            if (reste == 0 && centaines > 1) {
                texte.append('s');
            }
            if (reste > 0) {
                texte.append(' ');
            }
        }
        if (reste > 0) {
            texte.append(dizaines(reste));
        }
        return texte.toString();
    }

    private static String dizaines(long valeur) {
        if (valeur < 17) {
            return UNITES[(int) valeur];
        }
        if (valeur < 20) {
            return "dix-" + UNITES[(int) valeur - 10];
        }
        if (valeur < 70) {
            long dizaine = valeur / 10;
            long unite = valeur % 10;
            String base = DIZAINES[(int) dizaine];
            if (unite == 0) {
                return base;
            }
            return unite == 1 ? base + " et un" : base + "-" + UNITES[(int) unite];
        }
        if (valeur < 80) {
            long reste = valeur - 60;
            if (reste == 11) {
                return "soixante et onze";
            }
            return "soixante-" + dizaines(reste);
        }
        long reste = valeur - 80;
        if (reste == 0) {
            return "quatre-vingts";
        }
        return "quatre-vingt-" + dizaines(reste);
    }
}
