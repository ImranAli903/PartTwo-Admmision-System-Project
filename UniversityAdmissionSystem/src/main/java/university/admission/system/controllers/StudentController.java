package university.admission.system.controllers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import university.admission.system.entity.Student;
import university.admission.system.service.StudentService;

import java.util.Optional;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*", maxAge = 3600)
public class StudentController {

    private final StudentService studentService;

    @Autowired
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<?> createStudent( @RequestBody Student student, @RequestParam Long userId) {
        try {
            Student createdStudent = studentService.createStudent(userId, student);
            return ResponseEntity.ok(createdStudent);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
  //  @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER') or @studentService.canAccessStudent(#id, authentication.principal.username)")
    public ResponseEntity<?> getStudent(@PathVariable Long id) {
        try {
            Student student = studentService.getStudentById(id);
            return ResponseEntity.ok(student);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<Page<Student>> getAllStudents(Pageable pageable) {
        Page<Student> students = studentService.findAllStudents(pageable);
        return ResponseEntity.ok(students);
    }

    @GetMapping("/search")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<Page<Student>> searchStudents(
            @RequestParam String keyword, 
            Pageable pageable) {
        Page<Student> students = studentService.searchStudents(keyword, pageable);
        return ResponseEntity.ok(students);
    }

    @PutMapping("/{id}")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER') or @studentService.canAccessStudent(#id, authentication.principal.username)")
    public ResponseEntity<?> updateStudent(@PathVariable Long id,  @RequestBody Student studentDetails) {
        try {
            Student updatedStudent = studentService.updateStudent(id, studentDetails);
            return ResponseEntity.ok(updatedStudent);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
   // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/by-user/{userId}")
  //  @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER') or authentication.principal.id == #userId")
    public ResponseEntity<?> getStudentByUserId(@PathVariable Long userId) {
        Optional<Student> student = studentService.findByUserId(userId);
        return student.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-cnic/{cnic}")
   // @PreAuthorize("hasRole('ADMIN') or hasRole('VERIFIER')")
    public ResponseEntity<?> getStudentByCnic(@PathVariable String cnic) {
        Optional<Student> student = studentService.findByCnic(cnic);
        return student.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/count")
  //  @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> countActiveStudents() {
        Long count = studentService.countActiveStudents();
        return ResponseEntity.ok(count);
    }
}