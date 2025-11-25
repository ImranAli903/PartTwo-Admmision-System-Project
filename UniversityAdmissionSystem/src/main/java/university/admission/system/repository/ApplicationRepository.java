package university.admission.system.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import university.admission.system.entity.Application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Optional<Application> findByApplicationNumber(String applicationNumber);

    List<Application> findByStudentId(Long studentId);

    List<Application> findByProgramId(Long programId);

    List<Application> findByApplicationStatus(Application.ApplicationStatus status);

    Page<Application> findByApplicationStatus(Application.ApplicationStatus status, Pageable pageable);

    @Query("SELECT a FROM Application a WHERE a.student.id = :studentId AND a.program.id = :programId")
    Optional<Application> findByStudentAndProgram(@Param("studentId") Long studentId, @Param("programId") Long programId);

    @Query("SELECT a FROM Application a WHERE " +
           "LOWER(a.applicationNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.student.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.student.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.student.cnic) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Application> searchApplications(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT a FROM Application a WHERE a.applicationStatus IN (:statuses)")
    Page<Application> findByApplicationStatuses(@Param("statuses") List<Application.ApplicationStatus> statuses, Pageable pageable);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.applicationStatus = :status")
    Long countByApplicationStatus(@Param("status") Application.ApplicationStatus status);

    @Query("SELECT a.applicationStatus, COUNT(a) FROM Application a GROUP BY a.applicationStatus")
    List<Object[]> countApplicationsByStatus();

    @Query("SELECT COUNT(a) FROM Application a WHERE a.submissionDate >= :startDate AND a.submissionDate <= :endDate")
    Long countApplicationsInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM Application a WHERE a.isPaid = false AND a.submissionDate < :cutoffDate")
    List<Application> findUnpaidApplicationsOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

    @Query("SELECT a FROM Application a WHERE a.applicationStatus = 'PENDING' AND a.submissionDate < :cutoffDate")
    List<Application> findPendingApplicationsOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);
}