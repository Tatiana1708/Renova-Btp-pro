package com.renova.gestion.settings;

import com.renova.gestion.audit.AuditService;
import com.renova.gestion.settings.dto.CompanySettingsRequest;
import com.renova.gestion.settings.dto.CompanySettingsResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class SettingsService {

    private final CompanySettingsRepository repository;
    private final AuditService auditService;

    public SettingsService(CompanySettingsRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Transactional
    public CompanySettings getEntity() {
        return repository.findById(1L).orElseGet(() -> repository.save(CompanySettings.defaultInstance()));
    }

    @Transactional(readOnly = true)
    public CompanySettingsResponse obtenir() {
        return CompanySettingsResponse.from(getEntity());
    }

    @Transactional
    public CompanySettingsResponse modifier(CompanySettingsRequest request) {
        CompanySettings settings = getEntity();
        settings.setNomSociete(request.nomSociete().trim());
        settings.setSlogan(trim(request.slogan()));
        settings.setSpecialites(trim(request.specialites()));
        settings.setWhatsapp(trim(request.whatsapp()));
        settings.setAppel(trim(request.appel()));
        settings.setLogoData(trim(request.logoData()));
        settings.setAdresse(trim(request.adresse()));
        settings.setVille(trim(request.ville()));
        settings.setPays(trim(request.pays()));
        settings.setTelephone(trim(request.telephone()));
        settings.setEmail(trim(request.email()));
        settings.setNumeroContribuable(trim(request.numeroContribuable()));
        settings.setDevise(request.devise().trim().toUpperCase());
        settings.setTauxTva(request.tauxTva());
        settings.setMentionsLegales(trim(request.mentionsLegales()));
        settings.setConditionsPaiement(trim(request.conditionsPaiement()));
        settings.setAutoriserStockNegatif(request.autoriserStockNegatif());
        settings.setModifieLe(Instant.now());
        repository.save(settings);
        auditService.record("MODIFICATION_PARAMETRES", "CompanySettings", 1L, "Parametres de l'entreprise mis a jour");
        return CompanySettingsResponse.from(settings);
    }

    private String trim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
