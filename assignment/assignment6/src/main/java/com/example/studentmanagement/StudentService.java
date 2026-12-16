
package com.example.studentmanagement;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<StudentDTO> getAll() {
        return repository.findAll().stream().map(StudentDTO::new).toList();
    }

    public StudentDTO getById(Long id) {
        return new StudentDTO(find(id));
    }

    public StudentDTO create(StudentDTO dto) {
        return new StudentDTO(repository.save(toStudent(dto)));
    }

    public StudentDTO update(Long id, StudentDTO dto) {
        Student s = find(id);
        s.setName(dto.getName());
        s.setEmail(dto.getEmail());
        s.setDepartment(dto.getDepartment());
        s.setSemester(dto.getSemester());
        return new StudentDTO(repository.save(s));
    }

    public StudentDTO patch(Long id, StudentDTO dto) {
        Student s = find(id);
        if (dto.getName() != null) s.setName(dto.getName());
        if (dto.getEmail() != null) s.setEmail(dto.getEmail());
        if (dto.getDepartment() != null) s.setDepartment(dto.getDepartment());
        if (dto.getSemester() != null) s.setSemester(dto.getSemester());
        return new StudentDTO(repository.save(s));
    }

    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Student find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found: " + id));
    }

    private Student toStudent(StudentDTO dto) {
        return new Student(dto.getName(), dto.getEmail(),
                dto.getDepartment(), dto.getSemester());
    }
}
