package university.admission.system.controllers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import university.admission.system.entity.Document;
import university.admission.system.service.DocumentService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DocumentController {

    private final DocumentService documentService;

    @Autowired
    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload")
  //  @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<?> uploadDocument(
            @RequestParam Long studentId,
            @RequestParam Document.DocumentType documentType,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) Long applicationId) {
        try {
            Document document = documentService.uploadDocument(studentId, documentType, file, applicationId);
            return ResponseEntity.ok(document);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Failed to upload document: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/verify")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<?> verifyDocument(
            @PathVariable Long id,
            @RequestParam Long verifierId,
            @RequestParam Document.VerificationStatus status,
            @RequestParam(required = false) String notes) {
        try {
            Document document = documentService.verifyDocument(id, verifierId, status, notes);
            return ResponseEntity.ok(document);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
   // @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<?> updateDocument(
            @PathVariable Long id,
            @RequestParam MultipartFile file) {
        try {
            Document document = documentService.updateDocument(id, file);
            return ResponseEntity.ok(document);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Failed to update document: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
  //  @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteDocument(@PathVariable Long id) {
        try {
            documentService.deleteDocument(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER') or @documentService.canAccessDocument(#id, authentication.principal.username)")
    public ResponseEntity<?> getDocument(@PathVariable Long id) {
        try {
            Document document = documentService.getDocumentById(id);
            return ResponseEntity.ok(document);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/by-student/{studentId}")
  //  @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER') or authentication.principal.id == #studentId")
    public ResponseEntity<List<Document>> getDocumentsByStudent(@PathVariable Long studentId) {
        List<Document> documents = documentService.findDocumentsByStudent(studentId);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/by-application/{applicationId}")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<List<Document>> getDocumentsByApplication(@PathVariable Long applicationId) {
        List<Document> documents = documentService.findDocumentsByApplication(applicationId);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/by-type/{documentType}")
  //  @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<List<Document>> getDocumentsByType(@PathVariable Document.DocumentType documentType) {
        List<Document> documents = documentService.findDocumentsByType(documentType);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/by-verification-status/{status}")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<Page<Document>> getDocumentsByVerificationStatus(
            @PathVariable Document.VerificationStatus status, 
            Pageable pageable) {
        Page<Document> documents = documentService.findDocumentsByVerificationStatus(status, pageable);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/pending")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<Page<Document>> getPendingDocuments(Pageable pageable) {
        Page<Document> documents = documentService.findPendingDocuments(pageable);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/search")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<Page<Document>> searchDocuments(
            @RequestParam String keyword, 
            Pageable pageable) {
        Page<Document> documents = documentService.searchDocuments(keyword, pageable);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/count-by-verification-status")
   // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> countDocumentsByVerificationStatus(
            @RequestParam Document.VerificationStatus status) {
        Long count = documentService.countDocumentsByVerificationStatus(status);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count-by-type")
  //  @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Object[]>> countDocumentsByType() {
        List<Object[]> counts = documentService.countDocumentsByType();
        return ResponseEntity.ok(counts);
    }

    @GetMapping("/count-verified-by-user")
   // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> countDocumentsVerifiedByUser(@RequestParam Long userId) {
        Long count = documentService.countDocumentsVerifiedByUser(userId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/has-required-documents")
  //  @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<Boolean> hasRequiredDocuments(
            @RequestParam Long studentId,
            @RequestParam Long programId) {
        boolean hasRequired = documentService.hasRequiredDocuments(studentId, programId);
        return ResponseEntity.ok(hasRequired);
    }
}