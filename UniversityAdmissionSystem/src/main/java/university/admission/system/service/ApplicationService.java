package university.admission.system.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import university.admission.system.entity.Application;
import university.admission.system.entity.Program;
import university.admission.system.entity.Student;
import university.admission.system.repository.ApplicationRepository;
import university.admission.system.repository.ProgramRepository;
import university.admission.system.repository.StudentRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final ProgramRepository programRepository;

    @Autowired
    public ApplicationService(ApplicationRepository applicationRepository, 
                            StudentRepository studentRepository,
                            ProgramRepository programRepository) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.programRepository = programRepository;
    }

    public Application submitApplication(Long studentId, Long programId) {
        // Check if student already has an application for this program
        Optional<Application> existingApplication = applicationRepository.findByStudentAndProgram(studentId, programId);
        if (existingApplication.isPresent()) {
            throw new RuntimeException("Application already exists for this program");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new RuntimeException("Program not found"));

        if (!program.getIsActive()) {
            throw new RuntimeException("Program is not active");
        }

        Application application = new Application(student, program);
        return applicationRepository.save(application);
    }

    public Application updateApplicationStatus(Long id, Application.ApplicationStatus status, String reviewNotes) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        
        application.setApplicationStatus(status);
        application.setReviewNotes(reviewNotes);
        
        if (status == Application.ApplicationStatus.UNDER_REVIEW) {
            application.setReviewDate(LocalDateTime.now());
        } else if (status == Application.ApplicationStatus.ACCEPTED || 
                   status == Application.ApplicationStatus.REJECTED ||
                   status == Application.ApplicationStatus.WAITLISTED) {
            application.setDecisionDate(LocalDateTime.now());
        }
        
        return applicationRepository.save(application);
    }

    public Application markAsPaid(Long id, String paymentReference) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        
        application.setIsPaid(true);
        application.setPaymentReference(paymentReference);
        
        return applicationRepository.save(application);
    }

    public Optional<Application> findByApplicationNumber(String applicationNumber) {
        return applicationRepository.findByApplicationNumber(applicationNumber);
    }

    public List<Application> findApplicationsByStudent(Long studentId) {
        return applicationRepository.findByStudentId(studentId);
    }

    public List<Application> findApplicationsByProgram(Long programId) {
        return applicationRepository.findByProgramId(programId);
    }

    public List<Application> findApplicationsByStatus(Application.ApplicationStatus status) {
        return applicationRepository.findByApplicationStatus(status);
    }

    public Page<Application> findApplicationsByStatus(Application.ApplicationStatus status, Pageable pageable) {
        return applicationRepository.findByApplicationStatus(status, pageable);
    }

    public Page<Application> findAllApplications(Pageable pageable) {
        return applicationRepository.findAll(pageable);
    }

    public Page<Application> searchApplications(String keyword, Pageable pageable) {
        return applicationRepository.searchApplications(keyword, pageable);
    }

    public Application getApplicationById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }

    public Long countApplicationsByStatus(Application.ApplicationStatus status) {
        return applicationRepository.countByApplicationStatus(status);
    }

    public List<Object[]> countApplicationsByStatus() {
        return applicationRepository.countApplicationsByStatus();
    }

    public Long countApplicationsInDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return applicationRepository.countApplicationsInDateRange(startDate, endDate);
    }

    public boolean canApplyToProgram(Long studentId, Long programId) {
        Optional<Application> existingApplication = applicationRepository.findByStudentAndProgram(studentId, programId);
        return existingApplication.isEmpty();
    }

    public List<Application> findPendingApplications() {
        return applicationRepository.findByApplicationStatus(Application.ApplicationStatus.PENDING);
    }

    public List<Application> findUnderReviewApplications() {
        return applicationRepository.findByApplicationStatus(Application.ApplicationStatus.UNDER_REVIEW);
    }
}