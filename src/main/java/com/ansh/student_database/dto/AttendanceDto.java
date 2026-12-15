package com.ansh.student_database.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceDto {
    private Long studentId;
    private String studentName;
    private String rollNumber;
    private String status; // "PRESENT", "ABSENT"
    private LocalDate date;
}

