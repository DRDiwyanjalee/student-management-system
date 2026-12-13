
package lk.ousl.api.demo.service;

import lk.ousl.api.demo.model.Student;
import lk.ousl.api.demo.repository.StudentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public Student getStudentById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                ));
    }

    public Student createStudent(Student student) {

        if (repository.existsByStudentId(student.getStudentId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student ID already exists"
            );
        }

        if (repository.existsByEmail(student.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        return repository.save(student);
    }

    public Student updateStudent(Long id, Student updatedStudent) {

        Student existingStudent = getStudentById(id);

        if (!existingStudent.getStudentId()
                .equals(updatedStudent.getStudentId())
                && repository.existsByStudentId(updatedStudent.getStudentId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student ID already exists"
            );
        }

        if (!existingStudent.getEmail()
                .equals(updatedStudent.getEmail())
                && repository.existsByEmail(updatedStudent.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        existingStudent.setStudentId(updatedStudent.getStudentId());
        existingStudent.setFirstName(updatedStudent.getFirstName());
        existingStudent.setLastName(updatedStudent.getLastName());
        existingStudent.setEmail(updatedStudent.getEmail());
        existingStudent.setPhone(updatedStudent.getPhone());
        existingStudent.setCourse(updatedStudent.getCourse());
        existingStudent.setEnrollmentDate(updatedStudent.getEnrollmentDate());

        return repository.save(existingStudent);
    }

    public void deleteStudent(Long id) {
        Student student = getStudentById(id);
        repository.delete(student);
    }
}
