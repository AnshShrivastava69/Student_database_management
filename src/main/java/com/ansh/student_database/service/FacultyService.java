package com.ansh.student_database.service;

import com.ansh.student_database.entity.Assignment;
import com.ansh.student_database.entity.Marks;
import com.ansh.student_database.entity.Student;
import com.ansh.student_database.entity.Subject;
import com.ansh.student_database.entity.Submission;
import com.ansh.student_database.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class FacultyService {

    @Autowired
    private MarksRepository marksRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    // Marks Upload
    public Marks uploadMarks(Long studentId, Long subjectId, String examType, Double marksObtained, Double maxMarks) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        Optional<Marks> existingMarks = marksRepository.findByStudentIdAndSubjectIdAndExamType(studentId, subjectId, examType);
        
        Marks marks = existingMarks.orElse(new Marks());
        marks.setStudent(student);
        marks.setSubject(subject);
        marks.setExamType(examType);
        marks.setMarksObtained(marksObtained);
        marks.setMaxMarks(maxMarks);

        return marksRepository.save(marks);
    }

    // Assignment Upload
    public Assignment createAssignment(Long subjectId, String title, String description, LocalDate dueDate) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        Assignment assignment = Assignment.builder()
                .subject(subject)
                .title(title)
                .description(description)
                .dueDate(dueDate)
                .build();

        return assignmentRepository.save(assignment);
    }

    public List<Assignment> getAssignmentsBySubject(Long subjectId) {
        return assignmentRepository.findBySubjectId(subjectId);
    }

    // Submissions review
    public List<Submission> getSubmissionsByAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId);
    }

    public Submission gradeSubmission(Long submissionId, Double marks, String feedback) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));
        
        submission.setMarksObtained(marks);
        submission.setFeedback(feedback);
        submission.setStatus("GRADED");
        
        return submissionRepository.save(submission);
    }
}

