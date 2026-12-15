package com.ansh.student_database.repository;

import com.ansh.student_database.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByStudentId(Long studentId);
    List<Attendance> findByStudentIdAndSubjectId(Long studentId, Long subjectId);
    List<Attendance> findBySubjectIdAndDate(Long subjectId, LocalDate date);
    long countByStudentIdAndStatus(Long studentId, String status);
    long countByStudentIdAndSubjectIdAndStatus(Long studentId, Long subjectId, String status);
    long countByStudentId(Long studentId);
    long countByStudentIdAndSubjectId(Long studentId, Long subjectId);
}

