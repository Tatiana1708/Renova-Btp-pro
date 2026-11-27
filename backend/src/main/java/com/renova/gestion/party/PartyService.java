package com.renova.gestion.party;

import com.renova.gestion.audit.AuditService;
import com.renova.gestion.common.ApiException;
import com.renova.gestion.common.PageResponse;
import com.renova.gestion.party.dto.PartyRequest;
import com.renova.gestion.party.dto.PartyResponse;
import com.renova.gestion.sales.CommercialDocumentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class PartyService {

    private final PartyRepository repository;
    private final CommercialDocumentRepository documentRepository;
    private final AuditService auditService;

    public PartyService(PartyRepository repository, CommercialDocumentRepository documentRepository,
                        AuditService auditService) {
        this.repository = repository;
        this.documentRepository = documentRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<PartyResponse> lister(PartyType type, String recherche, Boolean actif, int page, int taille) {
        String filtre = recherche == null || recherche.isBlank() ? "" : recherche.trim().toLowerCase(Locale.ROOT);
        String motif = "%" + filtre + "%";
        Page<Party> resultat = repository.search(type, filtre, motif, actif != null,
                Boolean.TRUE.equals(actif), PageRequest.of(page, Math.min(taille, 100)));
        return PageResponse.from(resultat, p -> PartyResponse.from(p, documentRepository.countByPartyId(p.getId())));
    }

    @Transactional(readOnly = true)
    public PartyResponse obtenir(Long id) {
        Party party = require(id);
        return PartyResponse.from(party, documentRepository.countByPartyId(party.getId()));
    }

    @Transactional
    public PartyResponse creer(PartyRequest request) {
        Party party = new Party();
        party.setType(request.type());
        party.setCode(blankToNull(request.code()) == null ? nextCode(request.type()) : request.code().trim().toUpperCase(Locale.ROOT));
        if (repository.existsByCodeIgnoreCase(party.getCode())) {
            throw ApiException.conflict("Ce code est deja utilise par un autre tiers.");
        }
        apply(party, request);
        repository.save(party);
        auditService.record("CREATION_TIERS", "Party", party.getId(),
                request.type() + " " + party.getNom() + " (" + party.getCode() + ")");
        return PartyResponse.from(party, 0);
    }

    @Transactional
    public PartyResponse modifier(Long id, PartyRequest request) {
        Party party = require(id);
        if (request.type() != party.getType()) {
            throw ApiException.badRequest("Le type d'un tiers ne peut pas etre modifie.");
        }
        String code = blankToNull(request.code());
        if (code != null) {
            String normalized = code.trim().toUpperCase(Locale.ROOT);
            repository.findByCodeIgnoreCase(normalized).ifPresent(other -> {
                if (!other.getId().equals(id)) {
                    throw ApiException.conflict("Ce code est deja utilise par un autre tiers.");
                }
            });
            party.setCode(normalized);
        }
        apply(party, request);
        repository.save(party);
        auditService.record("MODIFICATION_TIERS", "Party", id, "Tiers " + party.getNom() + " modifie");
        return PartyResponse.from(party, documentRepository.countByPartyId(party.getId()));
    }

    @Transactional
    public PartyResponse changerStatut(Long id, boolean actif) {
        Party party = require(id);
        party.setActif(actif);
        repository.save(party);
        auditService.record(actif ? "REACTIVATION_TIERS" : "DESACTIVATION_TIERS", "Party", id,
                "Tiers " + party.getNom());
        return PartyResponse.from(party, documentRepository.countByPartyId(id));
    }

    public Party require(Long id) {
        return repository.findById(id).orElseThrow(() -> ApiException.notFound("Tiers introuvable."));
    }

    public Party requireClient(Long id) {
        Party party = require(id);
        if (party.getType() != PartyType.CLIENT) {
            throw ApiException.badRequest("Le tiers selectionne n'est pas un client.");
        }
        return party;
    }

    private void apply(Party party, PartyRequest request) {
        party.setNom(request.nom().trim());
        party.setPersonneContact(blankToNull(request.personneContact()));
        party.setEmail(blankToNull(request.email()));
        party.setTelephone(blankToNull(request.telephone()));
        party.setAdresse(blankToNull(request.adresse()));
        party.setVille(blankToNull(request.ville()));
        party.setPays(blankToNull(request.pays()));
        party.setNumeroContribuable(blankToNull(request.numeroContribuable()));
        party.setNotes(blankToNull(request.notes()));
        party.setActif(request.actif());
    }

    private String nextCode(PartyType type) {
        String prefix = type == PartyType.CLIENT ? "CLI" : "FOU";
        long count = repository.countByType(type) + 1;
        String code;
        do {
            code = String.format("%s-%04d", prefix, count++);
        } while (repository.existsByCodeIgnoreCase(code));
        return code;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
