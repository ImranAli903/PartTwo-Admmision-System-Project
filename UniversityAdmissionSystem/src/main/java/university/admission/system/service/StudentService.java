package university.admission.system.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import university.admission.system.entity.Student;
import university.admission.system.entity.User;
import university.admission.system.repository.StudentRepository;
import university.admission.system.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @Autowired
    public StudentService(StudentRepository studentRepository, UserRepository userRepository) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    public Student createStudent(Long userId, Student student) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (studentRepository.existsByCnic(student.getCnic())) {
            throw new RuntimeException("Student with this CNIC already exists");
        }
        
        student.setUser(user);
        return studentRepository.save(student);
    }

    public Student updateStudent(Long id, Student studentDetails) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        // Check if CNIC is being changed and if it's already taken
        if (!student.getCnic().equals(studentDetails.getCnic()) && 
            studentRepository.existsByCnic(studentDetails.getCnic())) {
            throw new RuntimeException("CNIC already exists");
        }
        
        student.setFirstName(studentDetails.getFirstName());
        student.setLastName(studentDetails.getLastName());
        student.setDateOfBirth(studentDetails.getDateOfBirth());
        student.setGender(studentDetails.getGender());
        student.setPhone(studentDetails.getPhone());
        student.setAddress(studentDetails.getAddress());
        student.setCity(studentDetails.getCity());
        student.setState(studentDetails.getState());
        student.setCountry(studentDetails.getCountry());
        student.setPostalCode(studentDetails.getPostalCode());
        student.setCnic(studentDetails.getCnic());
        student.setFatherName(studentDetails.getFatherName());
        student.setFatherOccupation(studentDetails.getFatherOccupation());
        student.setFatherPhone(studentDetails.getFatherPhone());
        student.setEmergencyContact(studentDetails.getEmergencyContact());
        student.setPreviousInstitution(studentDetails.getPreviousInstitution());
        student.setPreviousDegree(studentDetails.getPreviousDegree());
        student.setPreviousMarks(studentDetails.getPreviousMarks());
        student.setPreviousGrade(studentDetails.getPreviousGrade());
        
        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        studentRepository.delete(student);
    }

    public Optional<Student> findByUserId(Long userId) {
        return studentRepository.findByUserId(userId);
    }

    public Optional<Student> findByCnic(String cnic) {
        return studentRepository.findByCnic(cnic);
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    public Page<Student> findAllStudents(Pageable pageable) {
        return studentRepository.findAllActiveStudents(pageable);
    }

    public Page<Student> searchStudents(String keyword, Pageable pageable) {
        return studentRepository.searchStudents(keyword, pageable);
    }

    public List<Student> findStudentsByCity(String city) {
        return studentRepository.findByCity(city);
    }

    public Long countActiveStudents() {
        return studentRepository.countActiveStudents();
    }

    public boolean isEligibleForProgram(Student student, Long programId) {
        // This method would implement eligibility checking logic
        // For now, returning true - you can add specific eligibility criteria
        return true;
    }

    public String getFullName(Long studentId) {
        return studentRepository.findById(studentId)
                .map(s -> s.getFirstName() + " " + s.getLastName())
                .orElse("Unknown");
    }
}