package com.ansh.student_database.repository;

import com.ansh.student_database.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmail(String email);
    Optional<Student> findByRollNumber(String rollNumber);
    Optional<Student> findByEnrollmentNumber(String enrollmentNumber);
    List<Student> findByIsApproved(Boolean isApproved);
    List<Student> findByDepartmentId(Long departmentId);
    List<Student> findByDepartmentIdAndCurrentSemester(Long departmentId, Integer semester);
}

