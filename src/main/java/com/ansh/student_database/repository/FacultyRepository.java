package com.ansh.student_database.repository;

import com.ansh.student_database.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FacultyRepository extends JpaRepository<Faculty, Long> {
    Optional<Faculty> findByEmail(String email);
    List<Faculty> findByIsApproved(Boolean isApproved);
    List<Faculty> findByDepartmentId(Long departmentId);
}

