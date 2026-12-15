package com.ansh.student_database.controller;

import com.ansh.student_database.dto.PerformanceDto;
import com.ansh.student_database.entity.Student;
import com.ansh.student_database.repository.StudentRepository;
import com.ansh.student_database.service.AcademicService;
import com.ansh.student_database.service.AttendanceService;
import com.ansh.student_database.service.PdfReportService;
import com.ansh.student_database.service.QrCodeService;
import com.ansh.student_database.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StudentService studentService;

    @Autowired
    private AcademicService academicService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private QrCodeService qrCodeService;

    @Autowired
    private PdfReportService pdfReportService;

    private Student getLoggedStudent(UserDetails userDetails) {
        return studentRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Student profile not found"));
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Student student = getLoggedStudent(userDetails);
        PerformanceDto performance = studentService.calculateStudentPerformance(student);
        
        model.addAttribute("student", student);
        model.addAttribute("performance", performance);
        model.addAttribute("announcements", academicService.getAnnouncementsForStudent(student.getDepartment().getId()));
        
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Student student = getLoggedStudent(userDetails);
        
        // Generate QR code for Student ID verification
        String verifyUrl = "https://college-portal.edu/verify/student?enrollment=" + student.getEnrollmentNumber();
        String qrCodeBase64 = qrCodeService.generateQrCodeBase64(verifyUrl, 150, 150);

        model.addAttribute("student", student);
        model.addAttribute("qrCode", qrCodeBase64);
        
        return "student/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam("name") String name,
                                Model model) {
        Student student = getLoggedStudent(userDetails);
        student.setName(name);
        studentRepository.save(student);
        return "redirect:/student/profile?saved=true";
    }

    @GetMapping("/calculator")
    public String calculator(Model model) {
        return "student/calculator";
    }

    @GetMapping("/report-card/download")
    public ResponseEntity<byte[]> downloadReportCard(@AuthenticationPrincipal UserDetails userDetails) {
        Student student = getLoggedStudent(userDetails);
        double attendancePercentage = attendanceService.getOverallAttendancePercentage(student.getId());
        byte[] pdfBytes = pdfReportService.generateReportCardPdf(student, attendancePercentage);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + student.getRollNumber() + "_report_card.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}

