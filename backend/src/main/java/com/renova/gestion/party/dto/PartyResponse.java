package com.renova.gestion.party.dto;

import com.renova.gestion.party.Party;
import com.renova.gestion.party.PartyType;

public record PartyResponse(
        Long id,
        String code,
        PartyType type,
        String nom,
        String personneContact,
        String email,
        String telephone,
        String adresse,
        String ville,
        String pays,
        String numeroContribuable,
        String notes,
        boolean actif,
        long nombreDocuments,
        String creeLe
) {
    public static PartyResponse from(Party party, long nombreDocuments) {
        return new PartyResponse(
                party.getId(),
                party.getCode(),
                party.getType(),
                party.getNom(),
                party.getPersonneContact(),
                party.getEmail(),
                party.getTelephone(),
                party.getAdresse(),
                party.getVille(),
                party.getPays(),
                party.getNumeroContribuable(),
                party.getNotes(),
                party.isActif(),
                nombreDocuments,
                party.getCreeLe() == null ? null : party.getCreeLe().toString());
    }
}
