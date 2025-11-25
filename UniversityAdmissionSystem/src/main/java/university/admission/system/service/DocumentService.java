package university.admission.system.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import university.admission.system.entity.Application;
import university.admission.system.entity.Document;
import university.admission.system.entity.Student;
import university.admission.system.entity.User;
import university.admission.system.repository.DocumentRepository;
import university.admission.system.repository.StudentRepository;
import university.admission.system.repository.UserRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @Value("${app.upload.dir:${user.home}/university-uploads}")
    private String uploadDir;

    @Autowired
    public DocumentService(DocumentRepository documentRepository,
                          StudentRepository studentRepository,
                          UserRepository userRepository) {
        this.documentRepository = documentRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    public Document uploadDocument(Long studentId, Document.DocumentType documentType,
                                   MultipartFile file, Long applicationId) throws IOException {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
        
        // Save file
        Path filePath = uploadPath.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath);

        // Create document entity
        Document document = new Document();
        document.setStudent(student);
        document.setDocumentType(documentType);
        document.setFileName(originalFilename);
        document.setFilePath(filePath.toString());
        document.setFileSize(file.getSize());
        document.setMimeType(file.getContentType());

        if (applicationId != null) {
            // Set application if provided
            Application application = new Application();
            application.setId(applicationId);
            document.setApplication(application);
        }

        return documentRepository.save(document);
    }

    public Document verifyDocument(Long documentId, Long verifierId, 
                                 Document.VerificationStatus status, String notes) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        User verifier = userRepository.findById(verifierId)
                .orElseThrow(() -> new RuntimeException("Verifier not found"));

        document.setVerificationStatus(status);
        document.setVerificationNotes(notes);
        document.setVerifiedBy(verifier);
        document.setVerifiedAt(LocalDateTime.now());
        document.setIsVerified(status == Document.VerificationStatus.VERIFIED);

        return documentRepository.save(document);
    }

    public Document updateDocument(Long documentId, MultipartFile file) throws IOException {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Delete old file
        Path oldFilePath = Paths.get(document.getFilePath());
        if (Files.exists(oldFilePath)) {
            Files.delete(oldFilePath);
        }

        // Save new file
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
        
        Path filePath = Paths.get(uploadDir).resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath);

        // Update document entity
        document.setFileName(originalFilename);
        document.setFilePath(filePath.toString());
        document.setFileSize(file.getSize());
        document.setMimeType(file.getContentType());
        document.setVerificationStatus(Document.VerificationStatus.PENDING);
        document.setIsVerified(false);
        document.setVerifiedBy(null);
        document.setVerifiedAt(null);
        document.setVerificationNotes(null);

        return documentRepository.save(document);
    }

    public void deleteDocument(Long documentId) throws IOException {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Delete file from filesystem
        Path filePath = Paths.get(document.getFilePath());
        if (Files.exists(filePath)) {
            Files.delete(filePath);
        }

        documentRepository.delete(document);
    }

    public List<Document> findDocumentsByStudent(Long studentId) {
        return documentRepository.findByStudentId(studentId);
    }

    public List<Document> findDocumentsByApplication(Long applicationId) {
        return documentRepository.findByApplicationId(applicationId);
    }

    public List<Document> findDocumentsByType(Document.DocumentType documentType) {
        return documentRepository.findByDocumentType(documentType);
    }

    public Page<Document> findDocumentsByVerificationStatus(Document.VerificationStatus status, Pageable pageable) {
        return documentRepository.findByVerificationStatus(status, pageable);
    }

    public Page<Document> findPendingDocuments(Pageable pageable) {
        return documentRepository.findPendingDocuments(pageable);
    }

    public Page<Document> searchDocuments(String keyword, Pageable pageable) {
        return documentRepository.searchDocuments(keyword, pageable);
    }

    public Document getDocumentById(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));
    }

    public Long countDocumentsByVerificationStatus(Document.VerificationStatus status) {
        return documentRepository.countByVerificationStatus(status);
    }

    public List<Object[]> countDocumentsByType() {
        return documentRepository.countDocumentsByType();
    }

    public List<Object[]> countDocumentsByVerificationStatus() {
        return documentRepository.countDocumentsByVerificationStatus();
    }

    public boolean hasRequiredDocuments(Long studentId, Long programId) {
        List<Document> documents = documentRepository.findByStudentId(studentId);
        // Check if student has all required document types
        // This logic can be enhanced based on program-specific requirements
        return documents.stream()
                .anyMatch(d -> d.getDocumentType() == Document.DocumentType.MATRIC_MARKSHEET) &&
               documents.stream()
                .anyMatch(d -> d.getDocumentType() == Document.DocumentType.INTER_MARKSHEET);
    }

    public Long countDocumentsVerifiedByUser(Long userId) {
        return documentRepository.countDocumentsVerifiedByUser(userId);
    }
}