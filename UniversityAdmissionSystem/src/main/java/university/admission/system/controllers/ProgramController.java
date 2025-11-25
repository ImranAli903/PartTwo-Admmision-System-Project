package university.admission.system.controllers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import university.admission.system.entity.Program;
import university.admission.system.service.ProgramService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/programs")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProgramController {

    private final ProgramService programService;

    @Autowired
    public ProgramController(ProgramService programService) {
        this.programService = programService;
    }

    @PostMapping
  //  @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createProgram( @RequestBody Program program) {
        try {
            Program createdProgram = programService.createProgram(program);
            return ResponseEntity.ok(createdProgram);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProgram(@PathVariable Long id) {
        try {
            Program program = programService.getProgramById(id);
            return ResponseEntity.ok(program);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Program>> getAllActivePrograms() {
        List<Program> programs = programService.findAllActivePrograms();
        return ResponseEntity.ok(programs);
    }

    @GetMapping("/all")
  //  @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<Page<Program>> getAllPrograms(Pageable pageable) {
        Page<Program> programs = programService.findAllPrograms(pageable);
        return ResponseEntity.ok(programs);
    }

    @GetMapping("/search")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<Page<Program>> searchPrograms(
            @RequestParam String keyword, 
            Pageable pageable) {
        Page<Program> programs = programService.searchPrograms(keyword, pageable);
        return ResponseEntity.ok(programs);
    }

    @GetMapping("/by-code/{programCode}")
    public ResponseEntity<?> getProgramByCode(@PathVariable String programCode) {
        Optional<Program> program = programService.findByProgramCode(programCode);
        return program.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-department/{department}")
    public ResponseEntity<List<Program>> getProgramsByDepartment(@PathVariable String department) {
        List<Program> programs = programService.findProgramsByDepartment(department);
        return ResponseEntity.ok(programs);
    }

    @GetMapping("/by-degree-type/{degreeType}")
    public ResponseEntity<List<Program>> getProgramsByDegreeType(@PathVariable Program.DegreeType degreeType) {
        List<Program> programs = programService.findProgramsByDegreeType(degreeType);
        return ResponseEntity.ok(programs);
    }

    @GetMapping("/eligible")
    public ResponseEntity<List<Program>> getEligiblePrograms(@RequestParam Double percentage) {
        List<Program> programs = programService.findEligiblePrograms(percentage);
        return ResponseEntity.ok(programs);
    }

    @GetMapping("/departments")
    public ResponseEntity<List<String>> getAllDepartments() {
        List<String> departments = programService.findAllDepartments();
        return ResponseEntity.ok(departments);
    }

    @PutMapping("/{id}")
   // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateProgram(@PathVariable Long id,  @RequestBody Program programDetails) {
        try {
            Program updatedProgram = programService.updateProgram(id, programDetails);
            return ResponseEntity.ok(updatedProgram);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteProgram(@PathVariable Long id) {
        try {
            programService.deleteProgram(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> countActivePrograms() {
        Long count = programService.countActivePrograms();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count-by-department")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Object[]>> countProgramsByDepartment() {
        List<Object[]> counts = programService.countProgramsByDepartment();
        return ResponseEntity.ok(counts);
    }
}