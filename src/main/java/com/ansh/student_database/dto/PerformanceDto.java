package com.ansh.student_database.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class PerformanceDto {
    private double overallAttendancePercentage;
    private int totalClasses;
    private int classesAttended;
    private double averageMarksPercentage;
    private double currentGpa;
    private double cgpa;
    private boolean isPlacementEligible;
    private List<String> eligibilityChecklist;
    private List<String> badges;
    
    // Subject-wise performance: Key: Subject Name, Value: Marks Obtained / Max Marks (Percentage)
    private Map<String, Double> subjectPerformanceMap;
    // Subject-wise attendance: Key: Subject Name, Value: Attendance Percentage
    private Map<String, Double> subjectAttendanceMap;
}

