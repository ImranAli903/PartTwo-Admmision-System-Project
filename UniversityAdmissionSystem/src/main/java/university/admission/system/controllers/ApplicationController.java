package university.admission.system.controllers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import university.admission.system.entity.Application;
import university.admission.system.service.ApplicationService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ApplicationController {

    private final ApplicationService applicationService;

    @Autowired
    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
  //  @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<?> submitApplication(
            @RequestParam Long studentId, 
            @RequestParam Long programId) {
        try {
            Application application = applicationService.submitApplication(studentId, programId);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER') or @applicationService.canAccessApplication(#id, authentication.principal.username)")
    public ResponseEntity<?> getApplication(@PathVariable Long id) {
        try {
            Application application = applicationService.getApplicationById(id);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/by-number/{applicationNumber}")
    public ResponseEntity<?> getApplicationByNumber(@PathVariable String applicationNumber) {
        Optional<Application> application = applicationService.findByApplicationNumber(applicationNumber);
        return application.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-student/{studentId}")
  //  @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER') or authentication.principal.id == #studentId")
    public ResponseEntity<List<Application>> getApplicationsByStudent(@PathVariable Long studentId) {
        List<Application> applications = applicationService.findApplicationsByStudent(studentId);
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/by-program/{programId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<List<Application>> getApplicationsByProgram(@PathVariable Long programId) {
        List<Application> applications = applicationService.findApplicationsByProgram(programId);
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/by-status/{status}")
  //  @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<Page<Application>> getApplicationsByStatus(
            @PathVariable Application.ApplicationStatus status, 
            Pageable pageable) {
        Page<Application> applications = applicationService.findApplicationsByStatus(status, pageable);
        return ResponseEntity.ok(applications);
    }

    @GetMapping
  //  @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<Page<Application>> getAllApplications(Pageable pageable) {
        Page<Application> applications = applicationService.findAllApplications(pageable);
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/search")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<Page<Application>> searchApplications(
            @RequestParam String keyword, 
            Pageable pageable) {
        Page<Application> applications = applicationService.searchApplications(keyword, pageable);
        return ResponseEntity.ok(applications);
    }

    @PutMapping("/{id}/status")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<?> updateApplicationStatus(
            @PathVariable Long id,
            @RequestParam Application.ApplicationStatus status,
            @RequestParam(required = false) String reviewNotes) {
        try {
            Application application = applicationService.updateApplicationStatus(id, status, reviewNotes);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/payment")
  //  @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<?> markAsPaid(
            @PathVariable Long id,
            @RequestParam String paymentReference) {
        try {
            Application application = applicationService.markAsPaid(id, paymentReference);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/pending")
  //  @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<List<Application>> getPendingApplications() {
        List<Application> applications = applicationService.findPendingApplications();
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/under-review")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<List<Application>> getUnderReviewApplications() {
        List<Application> applications = applicationService.findUnderReviewApplications();
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/count-by-status")
   // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Object[]>> countApplicationsByStatus() {
        List<Object[]> counts = applicationService.countApplicationsByStatus();
        return ResponseEntity.ok(counts);
    }

    @GetMapping("/count-in-date-range")
   // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> countApplicationsInDateRange(
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {
        Long count = applicationService.countApplicationsInDateRange(startDate, endDate);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/can-apply")
  //  @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<Boolean> canApplyToProgram(
            @RequestParam Long studentId,
            @RequestParam Long programId) {
        boolean canApply = applicationService.canApplyToProgram(studentId, programId);
        return ResponseEntity.ok(canApply);
    }
}