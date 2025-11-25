package university.admission.system.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import university.admission.system.entity.Program;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgramRepository extends JpaRepository<Program, Long> {

    Optional<Program> findByProgramCode(String programCode);

    List<Program> findByIsActiveTrue();

    List<Program> findByDepartmentAndIsActiveTrue(String department);

    List<Program> findByDegreeTypeAndIsActiveTrue(Program.DegreeType degreeType);

    @Query("SELECT p FROM Program p WHERE p.isActive = true AND " +
           "(LOWER(p.programName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.department) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.programCode) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Program> searchPrograms(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT DISTINCT p.department FROM Program p WHERE p.isActive = true ORDER BY p.department")
    List<String> findDistinctDepartments();

    @Query("SELECT p FROM Program p WHERE p.isActive = true AND p.minPercentageRequired <= :percentage")
    List<Program> findEligiblePrograms(@Param("percentage") Double percentage);

    @Query("SELECT COUNT(p) FROM Program p WHERE p.isActive = true")
    Long countActivePrograms();

    @Query("SELECT p.department, COUNT(p) FROM Program p WHERE p.isActive = true GROUP BY p.department")
    List<Object[]> countProgramsByDepartment();
}