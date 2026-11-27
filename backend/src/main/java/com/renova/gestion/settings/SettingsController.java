package com.renova.gestion.settings;

import com.renova.gestion.settings.dto.CompanySettingsRequest;
import com.renova.gestion.settings.dto.CompanySettingsResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/parametres")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping
    public CompanySettingsResponse obtenir() {
        return settingsService.obtenir();
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public CompanySettingsResponse modifier(@Valid @RequestBody CompanySettingsRequest request) {
        return settingsService.modifier(request);
    }
}
