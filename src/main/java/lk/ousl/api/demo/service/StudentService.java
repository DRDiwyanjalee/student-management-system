
package lk.ousl.api.demo.service;

import lk.ousl.api.demo.dto.StudentRequestDTO;
import lk.ousl.api.demo.dto.StudentResponseDTO;
import lk.ousl.api.demo.model.Student;
import lk.ousl.api.demo.repository.StudentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<StudentResponseDTO> getAllStudents() {
        return repository.findAll()
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    public StudentResponseDTO getStudentById(Long id) {
        Student student = findStudent(id);
        return convertToResponseDTO(student);
    }

    public StudentResponseDTO createStudent(StudentRequestDTO request) {

        if (repository.existsByStudentId(request.getStudentId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student ID already exists");
        }

        if (repository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        Student student = new Student();

        student.setStudentId(request.getStudentId());
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(request.getEmail());
        student.setPhone(request.getPhone());
        student.setCourse(request.getCourse());
        student.setEnrollmentDate(LocalDate.now());

        Student savedStudent = repository.save(student);

        return convertToResponseDTO(savedStudent);
    }

    public StudentResponseDTO updateStudent(
            Long id,
            StudentRequestDTO request) {

        Student existingStudent = findStudent(id);

        if (!existingStudent.getStudentId()
                .equals(request.getStudentId())
                && repository.existsByStudentId(request.getStudentId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student ID already exists");
        }

        if (!existingStudent.getEmail()
                .equals(request.getEmail())
                && repository.existsByEmail(request.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        existingStudent.setStudentId(request.getStudentId());
        existingStudent.setFirstName(request.getFirstName());
        existingStudent.setLastName(request.getLastName());
        existingStudent.setEmail(request.getEmail());
        existingStudent.setPhone(request.getPhone());
        existingStudent.setCourse(request.getCourse());

        Student updatedStudent = repository.save(existingStudent);

        return convertToResponseDTO(updatedStudent);
    }

    public void deleteStudent(Long id) {
        Student student = findStudent(id);
        repository.delete(student);
    }

    private Student findStudent(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));
    }

    private StudentResponseDTO convertToResponseDTO(Student student) {
        return new StudentResponseDTO(
                student.getId(),
                student.getStudentId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getPhone(),
                student.getCourse(),
                student.getEnrollmentDate());
    }
}
