package com.renova.gestion.sales;

import com.renova.gestion.common.PageResponse;
import com.renova.gestion.sales.dto.AnnulationRequest;
import com.renova.gestion.sales.dto.DocumentRequest;
import com.renova.gestion.sales.dto.DocumentResponse;
import com.renova.gestion.sales.dto.DocumentSummary;
import com.renova.gestion.sales.dto.PaymentRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Locale;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentPdfService pdfService;

    public DocumentController(DocumentService documentService, DocumentPdfService pdfService) {
        this.documentService = documentService;
        this.pdfService = pdfService;
    }

    @GetMapping
    public PageResponse<DocumentSummary> lister(
            @RequestParam(required = false) DocumentType type,
            @RequestParam(required = false) DocumentStatus statut,
            @RequestParam(required = false) Long partyId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
            @RequestParam(required = false) String recherche,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return documentService.lister(type, statut, partyId, du, au, recherche, page, taille);
    }

    @GetMapping("/{id}")
    public DocumentResponse obtenir(@PathVariable Long id) {
        return documentService.obtenir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse creer(@Valid @RequestBody DocumentRequest request) {
        return documentService.creer(request);
    }

    @PutMapping("/{id}")
    public DocumentResponse modifier(@PathVariable Long id, @Valid @RequestBody DocumentRequest request) {
        return documentService.modifier(id, request);
    }

    @PostMapping("/{id}/emettre")
    public DocumentResponse emettre(@PathVariable Long id) {
        return documentService.emettre(id);
    }

    @PostMapping("/{id}/convertir-facture")
    public DocumentResponse convertir(@PathVariable Long id) {
        return documentService.convertirEnFacture(id);
    }

    @GetMapping("/{id}/paiements")
    public java.util.List<DocumentSummary> paiements(@PathVariable Long id) {
        return documentService.paiements(id);
    }

    @PostMapping("/{id}/paiements")
    public DocumentResponse payer(@PathVariable Long id, @Valid @RequestBody PaymentRequest request) {
        return documentService.enregistrerPaiement(id, request);
    }

    @PostMapping("/{id}/annuler")
    public DocumentResponse annuler(@PathVariable Long id, @Valid @RequestBody AnnulationRequest request) {
        return documentService.annuler(id, request.motif());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        documentService.supprimerBrouillon(id);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        CommercialDocument doc = documentService.require(id);
        byte[] contenu = pdfService.generer(id);
        String nom = (doc.getNumero() == null ? "document-" + id : doc.getNumero())
                .replaceAll("[^A-Za-z0-9\\-]", "_") + ".pdf";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(nom.toLowerCase(Locale.ROOT)).build());
        headers.setCacheControl("no-store");
        return ResponseEntity.ok().headers(headers).body(contenu);
    }
}
