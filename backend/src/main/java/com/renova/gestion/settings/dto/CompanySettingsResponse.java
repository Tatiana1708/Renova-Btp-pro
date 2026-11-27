package com.renova.gestion.settings.dto;

import com.renova.gestion.settings.CompanySettings;

import java.math.BigDecimal;

public record CompanySettingsResponse(
        String nomSociete,
        String slogan,
        String specialites,
        String whatsapp,
        String appel,
        String logoData,
        String adresse,
        String ville,
        String pays,
        String telephone,
        String email,
        String numeroContribuable,
        String devise,
        BigDecimal tauxTva,
        String mentionsLegales,
        String conditionsPaiement,
        boolean autoriserStockNegatif
) {
    public static CompanySettingsResponse from(CompanySettings settings) {
        return new CompanySettingsResponse(
                settings.getNomSociete(),
                settings.getSlogan(),
                settings.getSpecialites(),
                settings.getWhatsapp(),
                settings.getAppel(),
                settings.getLogoData(),
                settings.getAdresse(),
                settings.getVille(),
                settings.getPays(),
                settings.getTelephone(),
                settings.getEmail(),
                settings.getNumeroContribuable(),
                settings.getDevise(),
                settings.getTauxTva(),
                settings.getMentionsLegales(),
                settings.getConditionsPaiement(),
                settings.isAutoriserStockNegatif());
    }
}
