package com.ansh.student_database.service;

import com.ansh.student_database.dto.FacultyDto;
import com.ansh.student_database.dto.StudentDto;
import com.ansh.student_database.entity.Department;
import com.ansh.student_database.entity.Faculty;
import com.ansh.student_database.entity.Student;
import com.ansh.student_database.mapper.DtoMapper;
import com.ansh.student_database.repository.DepartmentRepository;
import com.ansh.student_database.repository.FacultyRepository;
import com.ansh.student_database.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Student CRUD
    public List<StudentDto> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(DtoMapper::toStudentDto)
                .collect(Collectors.toList());
    }

    public List<StudentDto> getPendingStudents() {
        return studentRepository.findByIsApproved(false).stream()
                .map(DtoMapper::toStudentDto)
                .collect(Collectors.toList());
    }

    public void approveStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        student.setIsApproved(true);
        studentRepository.save(student);
    }

    public StudentDto saveStudent(StudentDto dto) {
        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));
        
        Student student;
        if (dto.getId() != null) {
            Student existing = studentRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            student = DtoMapper.toStudentEntity(dto, department);
            student.setPassword(existing.getPassword()); // Keep existing password
        } else {
            student = DtoMapper.toStudentEntity(dto, department);
            student.setPassword(passwordEncoder.encode("Password123")); // Default password
        }
        
        return DtoMapper.toStudentDto(studentRepository.save(student));
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    // Faculty CRUD
    public List<FacultyDto> getAllFaculty() {
        return facultyRepository.findAll().stream()
                .map(DtoMapper::toFacultyDto)
                .collect(Collectors.toList());
    }

    public List<FacultyDto> getPendingFaculty() {
        return facultyRepository.findByIsApproved(false).stream()
                .map(DtoMapper::toFacultyDto)
                .collect(Collectors.toList());
    }

    public void approveFaculty(Long facultyId) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new RuntimeException("Faculty not found"));
        faculty.setIsApproved(true);
        facultyRepository.save(faculty);
    }

    public FacultyDto saveFaculty(FacultyDto dto) {
        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));
        
        Faculty faculty;
        if (dto.getId() != null) {
            Faculty existing = facultyRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Faculty not found"));
            faculty = DtoMapper.toFacultyEntity(dto, department);
            faculty.setPassword(existing.getPassword()); // Keep password
        } else {
            faculty = DtoMapper.toFacultyEntity(dto, department);
            faculty.setPassword(passwordEncoder.encode("Password123")); // Default
        }
        
        return DtoMapper.toFacultyDto(facultyRepository.save(faculty));
    }

    public void deleteFaculty(Long id) {
        facultyRepository.deleteById(id);
    }

    // Dashboard Statistics Map
    public Map<String, Object> getAdminDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", studentRepository.count());
        stats.put("totalFaculty", facultyRepository.count());
        stats.put("totalDepartments", departmentRepository.count());

        // Students count by department
        List<Department> departments = departmentRepository.findAll();
        Map<String, Long> studentsByDept = new HashMap<>();
        for (Department dept : departments) {
            long count = studentRepository.findByDepartmentId(dept.getId()).size();
            studentsByDept.put(dept.getName(), count);
        }
        stats.put("studentsByDept", studentsByDept);

        return stats;
    }
}

