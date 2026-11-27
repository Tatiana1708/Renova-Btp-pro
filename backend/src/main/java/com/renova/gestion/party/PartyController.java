package com.renova.gestion.party;

import com.renova.gestion.common.PageResponse;
import com.renova.gestion.party.dto.PartyRequest;
import com.renova.gestion.party.dto.PartyResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/parties")
public class PartyController {

    private final PartyService partyService;

    public PartyController(PartyService partyService) {
        this.partyService = partyService;
    }

    @GetMapping
    public PageResponse<PartyResponse> lister(
            @RequestParam PartyType type,
            @RequestParam(required = false) String recherche,
            @RequestParam(required = false) Boolean actif,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return partyService.lister(type, recherche, actif, page, taille);
    }

    @GetMapping("/{id}")
    public PartyResponse obtenir(@PathVariable Long id) {
        return partyService.obtenir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartyResponse creer(@Valid @RequestBody PartyRequest request) {
        return partyService.creer(request);
    }

    @PutMapping("/{id}")
    public PartyResponse modifier(@PathVariable Long id, @Valid @RequestBody PartyRequest request) {
        return partyService.modifier(id, request);
    }

    @PatchMapping("/{id}/statut")
    public PartyResponse changerStatut(@PathVariable Long id, @RequestParam boolean actif) {
        return partyService.changerStatut(id, actif);
    }
}
