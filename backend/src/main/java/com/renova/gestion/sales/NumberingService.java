package com.renova.gestion.sales;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NumberingService {

    private final DocumentSequenceRepository repository;

    public NumberingService(DocumentSequenceRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public String prochainNumero(DocumentType type, int annee) {
        DocumentSequence sequence = repository.verrouiller(type, annee).orElseGet(() -> {
            DocumentSequence created = new DocumentSequence();
            created.setType(type);
            created.setAnnee(annee);
            created.setCompteur(0);
            return repository.saveAndFlush(created);
        });
        sequence.setCompteur(sequence.getCompteur() + 1);
        repository.save(sequence);
        return String.format("%s-%d-%06d", type.getPrefixe(), annee, sequence.getCompteur());
    }
}
