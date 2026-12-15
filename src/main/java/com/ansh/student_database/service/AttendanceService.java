package com.ansh.student_database.service;

import com.ansh.student_database.dto.AttendanceDto;
import com.ansh.student_database.entity.Attendance;
import com.ansh.student_database.entity.Student;
import com.ansh.student_database.entity.Subject;
import com.ansh.student_database.repository.AttendanceRepository;
import com.ansh.student_database.repository.StudentRepository;
import com.ansh.student_database.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    public void saveAttendanceList(Long subjectId, LocalDate date, List<AttendanceDto> attendanceDtos) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        for (AttendanceDto dto : attendanceDtos) {
            Student student = studentRepository.findById(dto.getStudentId())
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            // Check if record already exists for the student, subject, and date
            List<Attendance> existing = attendanceRepository.findBySubjectIdAndDate(subjectId, date);
            Attendance attendanceRecord = existing.stream()
                    .filter(a -> a.getStudent().getId().equals(student.getId()))
                    .findFirst()
                    .orElse(new Attendance());

            attendanceRecord.setStudent(student);
            attendanceRecord.setSubject(subject);
            attendanceRecord.setDate(date);
            attendanceRecord.setStatus(dto.getStatus());

            attendanceRepository.save(attendanceRecord);
        }
    }

    public List<Attendance> getAttendanceByStudent(Long studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }

    public double getOverallAttendancePercentage(Long studentId) {
        long totalClasses = attendanceRepository.countByStudentId(studentId);
        if (totalClasses == 0) return 100.0; // Assume 100% default if no records

        long attended = attendanceRepository.countByStudentIdAndStatus(studentId, "PRESENT");
        return ((double) attended / totalClasses) * 100.0;
    }

    public double getSubjectAttendancePercentage(Long studentId, Long subjectId) {
        long total = attendanceRepository.countByStudentIdAndSubjectId(studentId, subjectId);
        if (total == 0) return 100.0;

        long attended = attendanceRepository.countByStudentIdAndSubjectIdAndStatus(studentId, subjectId, "PRESENT");
        return ((double) attended / total) * 100.0;
    }
}

