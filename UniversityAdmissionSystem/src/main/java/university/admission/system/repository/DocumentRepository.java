package university.admission.system.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import university.admission.system.entity.Document;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByStudentId(Long studentId);

    List<Document> findByApplicationId(Long applicationId);

    List<Document> findByDocumentType(Document.DocumentType documentType);

    List<Document> findByVerificationStatus(Document.VerificationStatus verificationStatus);

    Page<Document> findByVerificationStatus(Document.VerificationStatus verificationStatus, Pageable pageable);

    @Query("SELECT d FROM Document d WHERE d.student.id = :studentId AND d.documentType = :documentType")
    List<Document> findByStudentAndDocumentType(@Param("studentId") Long studentId, 
                                               @Param("documentType") Document.DocumentType documentType);

    @Query("SELECT d FROM Document d WHERE d.verificationStatus = 'PENDING'")
    Page<Document> findPendingDocuments(Pageable pageable);

    @Query("SELECT d FROM Document d WHERE " +
           "LOWER(d.student.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.student.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.student.cnic) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Document> searchDocuments(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT COUNT(d) FROM Document d WHERE d.verificationStatus = :status")
    Long countByVerificationStatus(@Param("status") Document.VerificationStatus status);

    @Query("SELECT d.documentType, COUNT(d) FROM Document d GROUP BY d.documentType")
    List<Object[]> countDocumentsByType();

    @Query("SELECT d.verificationStatus, COUNT(d) FROM Document d GROUP BY d.verificationStatus")
    List<Object[]> countDocumentsByVerificationStatus();

    @Query("SELECT COUNT(d) FROM Document d WHERE d.verifiedBy.id = :userId")
    Long countDocumentsVerifiedByUser(@Param("userId") Long userId);
}