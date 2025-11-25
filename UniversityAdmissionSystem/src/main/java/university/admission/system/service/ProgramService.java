package university.admission.system.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import university.admission.system.entity.Program;
import university.admission.system.repository.ProgramRepository;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProgramService {

    private final ProgramRepository programRepository;

    @Autowired
    public ProgramService(ProgramRepository programRepository) {
        this.programRepository = programRepository;
    }

    public Program createProgram(Program program) {
        if (programRepository.findByProgramCode(program.getProgramCode()).isPresent()) {
            throw new RuntimeException("Program code already exists");
        }
        return programRepository.save(program);
    }

    public Program updateProgram(Long id, Program programDetails) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Program not found"));
        
        // Check if program code is being changed and if it's already taken
        if (!program.getProgramCode().equals(programDetails.getProgramCode()) && 
            programRepository.findByProgramCode(programDetails.getProgramCode()).isPresent()) {
            throw new RuntimeException("Program code already exists");
        }
        
        program.setProgramCode(programDetails.getProgramCode());
        program.setProgramName(programDetails.getProgramName());
        program.setDepartment(programDetails.getDepartment());
        program.setDegreeType(programDetails.getDegreeType());
        program.setDurationYears(programDetails.getDurationYears());
        program.setTotalSemesters(programDetails.getTotalSemesters());
        program.setDescription(programDetails.getDescription());
        program.setEligibilityCriteria(programDetails.getEligibilityCriteria());
        program.setMinPercentageRequired(programDetails.getMinPercentageRequired());
        program.setMaxAgeLimit(programDetails.getMaxAgeLimit());
        program.setApplicationFee(programDetails.getApplicationFee());
        program.setTuitionFeePerSemester(programDetails.getTuitionFeePerSemester());
        program.setSeatsAvailable(programDetails.getSeatsAvailable());
        program.setIsActive(programDetails.getIsActive());
        
        return programRepository.save(program);
    }

    public void deleteProgram(Long id) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Program not found"));
        program.setIsActive(false);
        programRepository.save(program);
    }

    public Optional<Program> findByProgramCode(String programCode) {
        return programRepository.findByProgramCode(programCode);
    }

    public Program getProgramById(Long id) {
        return programRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Program not found"));
    }

    public List<Program> findAllActivePrograms() {
        return programRepository.findByIsActiveTrue();
    }

    public Page<Program> findAllPrograms(Pageable pageable) {
        return programRepository.findAll(pageable);
    }

    public Page<Program> searchPrograms(String keyword, Pageable pageable) {
        return programRepository.searchPrograms(keyword, pageable);
    }

    public List<Program> findProgramsByDepartment(String department) {
        return programRepository.findByDepartmentAndIsActiveTrue(department);
    }

    public List<Program> findProgramsByDegreeType(Program.DegreeType degreeType) {
        return programRepository.findByDegreeTypeAndIsActiveTrue(degreeType);
    }

    public List<Program> findEligiblePrograms(Double percentage) {
        return programRepository.findEligiblePrograms(percentage);
    }

    public List<String> findAllDepartments() {
        return programRepository.findDistinctDepartments();
    }

    public Long countActivePrograms() {
        return programRepository.countActivePrograms();
    }

    public List<Object[]> countProgramsByDepartment() {
        return programRepository.countProgramsByDepartment();
    }

    public boolean isProgramAvailable(Long programId) {
        return programRepository.findById(programId)
                .map(Program::getIsActive)
                .orElse(false);
    }
}