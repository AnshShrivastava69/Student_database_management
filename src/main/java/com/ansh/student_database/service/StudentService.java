package com.ansh.student_database.service;

import com.ansh.student_database.dto.PerformanceDto;
import com.ansh.student_database.entity.Attendance;
import com.ansh.student_database.entity.Marks;
import com.ansh.student_database.entity.Student;
import com.ansh.student_database.entity.Subject;
import com.ansh.student_database.repository.AttendanceRepository;
import com.ansh.student_database.repository.MarksRepository;
import com.ansh.student_database.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudentService {

    @Autowired
    private MarksRepository marksRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private AttendanceService attendanceService;

    public PerformanceDto calculateStudentPerformance(Student student) {
        Long studentId = student.getId();

        // 1. Attendance Analytics
        long totalClasses = attendanceRepository.countByStudentId(studentId);
        long attended = attendanceRepository.countByStudentIdAndStatus(studentId, "PRESENT");
        double overallAttendancePct = totalClasses == 0 ? 100.0 : ((double) attended / totalClasses) * 100.0;

        // 2. Marks Analytics
        List<Marks> marksList = marksRepository.findByStudentId(studentId);
        double totalObtained = 0;
        double totalMax = 0;
        
        // Subject-wise Marks Maps
        Map<String, Double> subjectPerformance = new HashMap<>();
        Map<Long, Double> subjectAggregateObtained = new HashMap<>();
        Map<Long, Double> subjectAggregateMax = new HashMap<>();
        Map<Long, String> subjectNames = new HashMap<>();

        for (Marks mark : marksList) {
            totalObtained += mark.getMarksObtained();
            totalMax += mark.getMaxMarks();

            Long subId = mark.getSubject().getId();
            subjectNames.put(subId, mark.getSubject().getName());
            subjectAggregateObtained.put(subId, subjectAggregateObtained.getOrDefault(subId, 0.0) + mark.getMarksObtained());
            subjectAggregateMax.put(subId, subjectAggregateMax.getOrDefault(subId, 0.0) + mark.getMaxMarks());
        }

        for (Long subId : subjectAggregateObtained.keySet()) {
            double obtained = subjectAggregateObtained.get(subId);
            double max = subjectAggregateMax.get(subId);
            double pct = max == 0 ? 0.0 : (obtained / max) * 100.0;
            subjectPerformance.put(subjectNames.get(subId), pct);
        }

        double averageMarksPct = totalMax == 0 ? 0.0 : (totalObtained / totalMax) * 100.0;

        // 3. GPA & CGPA Calculation
        double totalGradePoints = 0;
        double totalCredits = 0;
        boolean hasBacklogs = false;

        List<Subject> subjects = subjectRepository.findByCourseIdAndSemester(
                student.getDepartment().getCourses().get(0).getId(), // Get default course
                student.getCurrentSemester()
        );

        for (Subject subject : subjects) {
            Long subId = subject.getId();
            double subObtained = subjectAggregateObtained.getOrDefault(subId, 0.0);
            double subMax = subjectAggregateMax.getOrDefault(subId, 0.0);
            double subPct = subMax == 0 ? 0.0 : (subObtained / subMax) * 100.0;

            double gradePoints = getGradePoint(subPct);
            if (gradePoints == 0.0 && subMax > 0) {
                hasBacklogs = true;
            }
            totalGradePoints += gradePoints * subject.getCredits();
            totalCredits += subject.getCredits();
        }

        double currentGpa = totalCredits == 0 ? 0.0 : totalGradePoints / totalCredits;
        double cgpa = currentGpa; // Simplified for demo to equal current semester GPA

        // 4. Placement Eligibility Checker
        List<String> checklist = new ArrayList<>();
        boolean isPlacementEligible = true;

        if (overallAttendancePct >= 75.0) {
            checklist.add("Pass: Attendance matches minimum requirement (75%) [Current: " + String.format("%.2f%%", overallAttendancePct) + "]");
        } else {
            isPlacementEligible = false;
            checklist.add("Fail: Attendance is below 75% [Current: " + String.format("%.2f%%", overallAttendancePct) + "]");
        }

        if (averageMarksPct >= 60.0) {
            checklist.add("Pass: Average marks match minimum requirement (60%) [Current: " + String.format("%.2f%%", averageMarksPct) + "]");
        } else {
            isPlacementEligible = false;
            checklist.add("Fail: Average marks are below 60% [Current: " + String.format("%.2f%%", averageMarksPct) + "]");
        }

        if (!hasBacklogs) {
            checklist.add("Pass: No active semester backlogs");
        } else {
            isPlacementEligible = false;
            checklist.add("Fail: Contains active semester backlogs");
        }

        // 5. Achievement Badges System
        List<String> badgesList = new ArrayList<>();
        if (overallAttendancePct >= 95.0) {
            badgesList.add("ATTENDANCE_CHAMPION");
        }
        if (averageMarksPct >= 85.0) {
            badgesList.add("ACADEMIC_SCHOLAR");
        }
        if (overallAttendancePct >= 75.0 && averageMarksPct >= 65.0 && !hasBacklogs) {
            badgesList.add("CONSISTENT_PERFORMER");
        }

        // Subject-wise attendance calculation
        Map<String, Double> subjectAttendance = new HashMap<>();
        for (Subject subject : subjects) {
            double subjectAttPct = attendanceService.getSubjectAttendancePercentage(studentId, subject.getId());
            subjectAttendance.put(subject.getName(), subjectAttPct);
        }

        return PerformanceDto.builder()
                .overallAttendancePercentage(overallAttendancePct)
                .totalClasses((int) totalClasses)
                .classesAttended((int) attended)
                .averageMarksPercentage(averageMarksPct)
                .currentGpa(currentGpa)
                .cgpa(cgpa)
                .isPlacementEligible(isPlacementEligible)
                .eligibilityChecklist(checklist)
                .badges(badgesList)
                .subjectPerformanceMap(subjectPerformance)
                .subjectAttendanceMap(subjectAttendance)
                .build();
    }

    private double getGradePoint(double pct) {
        if (pct >= 90.0) return 10.0;
        if (pct >= 80.0) return 9.0;
        if (pct >= 70.0) return 8.0;
        if (pct >= 60.0) return 7.0;
        if (pct >= 50.0) return 6.0;
        if (pct >= 40.0) return 5.0;
        return 0.0;
    }
}

