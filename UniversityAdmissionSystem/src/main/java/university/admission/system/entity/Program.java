package university.admission.system.entity;

import jakarta.persistence.*;
//import jakarta.validation.constraints.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "programs")
@EntityListeners(AuditingEntityListener.class)
public class Program {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

   // @NotBlank(message = "Program code is required")
   // @Size(max = 20, message = "Program code must not exceed 20 characters")
    @Column(name = "program_code", unique = true, nullable = false)
    private String programCode;

  //  @NotBlank(message = "Program name is required")
  //  @Size(max = 200, message = "Program name must not exceed 200 characters")
    @Column(name = "program_name", nullable = false)
    private String programName;

  //  @NotBlank(message = "Department is required")
  //  @Size(max = 100, message = "Department must not exceed 100 characters")
    @Column(nullable = false)
    private String department;

    @Enumerated(EnumType.STRING)
    @Column(name = "degree_type", nullable = false)
    private DegreeType degreeType;

  //  @Min(value = 1, message = "Duration must be at least 1 year")
 //   @Max(value = 8, message = "Duration must not exceed 8 years")
    @Column(name = "duration_years", nullable = false)
    private Integer durationYears;

  //  @Min(value = 1, message = "Total semesters must be at least 1")
  //  @Max(value = 16, message = "Total semesters must not exceed 16")
    @Column(name = "total_semesters", nullable = false)
    private Integer totalSemesters;

    @Column(columnDefinition = "TEXT")
    private String description;

  //  @NotBlank(message = "Eligibility criteria is required")
    @Column(name = "eligibility_criteria", columnDefinition = "TEXT", nullable = false)
    private String eligibilityCriteria;

  //  @DecimalMin(value = "0.0", inclusive = false, message = "Minimum percentage must be greater than 0")
  //  @DecimalMax(value = "100.0", inclusive = true, message = "Minimum percentage must not exceed 100")
    @Column(name = "min_percentage_required", precision = 5, scale = 2, nullable = false)
    private BigDecimal minPercentageRequired;

   // @Min(value = 16, message = "Age limit must be at least 16")
  //  @Max(value = 100, message = "Age limit must not exceed 100")
    @Column(name = "max_age_limit")
    private Integer maxAgeLimit;

   // @DecimalMin(value = "0.0", inclusive = false, message = "Application fee must be greater than 0")
  //  @Digits(integer = 10, fraction = 2, message = "Application fee must have valid format")
    @Column(name = "application_fee", nullable = false)
    private BigDecimal applicationFee;

  //  @DecimalMin(value = "0.0", inclusive = false, message = "Tuition fee must be greater than 0")
  //  @Digits(integer = 10, fraction = 2, message = "Tuition fee must have valid format")
    @Column(name = "tuition_fee_per_semester", nullable = false)
    private BigDecimal tuitionFeePerSemester;

  //  @Min(value = 1, message = "Seats available must be at least 1")
  //  @Max(value = 1000, message = "Seats available must not exceed 1000")
    @Column(name = "seats_available", nullable = false)
    private Integer seatsAvailable;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum DegreeType {
        BACHELORS, MASTERS, PHD, DIPLOMA
    }

    // Constructors
    public Program() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProgramCode() {
        return programCode;
    }

    public void setProgramCode(String programCode) {
        this.programCode = programCode;
    }

    public String getProgramName() {
        return programName;
    }

    public void setProgramName(String programName) {
        this.programName = programName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public DegreeType getDegreeType() {
        return degreeType;
    }

    public void setDegreeType(DegreeType degreeType) {
        this.degreeType = degreeType;
    }

    public Integer getDurationYears() {
        return durationYears;
    }

    public void setDurationYears(Integer durationYears) {
        this.durationYears = durationYears;
    }

    public Integer getTotalSemesters() {
        return totalSemesters;
    }

    public void setTotalSemesters(Integer totalSemesters) {
        this.totalSemesters = totalSemesters;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEligibilityCriteria() {
        return eligibilityCriteria;
    }

    public void setEligibilityCriteria(String eligibilityCriteria) {
        this.eligibilityCriteria = eligibilityCriteria;
    }

    public BigDecimal getMinPercentageRequired() {
        return minPercentageRequired;
    }

    public void setMinPercentageRequired(BigDecimal minPercentageRequired) {
        this.minPercentageRequired = minPercentageRequired;
    }

    public Integer getMaxAgeLimit() {
        return maxAgeLimit;
    }

    public void setMaxAgeLimit(Integer maxAgeLimit) {
        this.maxAgeLimit = maxAgeLimit;
    }

    public BigDecimal getApplicationFee() {
        return applicationFee;
    }

    public void setApplicationFee(BigDecimal applicationFee) {
        this.applicationFee = applicationFee;
    }

    public BigDecimal getTuitionFeePerSemester() {
        return tuitionFeePerSemester;
    }

    public void setTuitionFeePerSemester(BigDecimal tuitionFeePerSemester) {
        this.tuitionFeePerSemester = tuitionFeePerSemester;
    }

    public Integer getSeatsAvailable() {
        return seatsAvailable;
    }

    public void setSeatsAvailable(Integer seatsAvailable) {
        this.seatsAvailable = seatsAvailable;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}