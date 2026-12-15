package com.ansh.student_database.controller;

import com.ansh.student_database.dto.AttendanceDto;
import com.ansh.student_database.entity.*;
import com.ansh.student_database.repository.FacultyRepository;
import com.ansh.student_database.repository.StudentRepository;
import com.ansh.student_database.service.AcademicService;
import com.ansh.student_database.service.AttendanceService;
import com.ansh.student_database.service.FacultyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/faculty")
public class FacultyController {

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AcademicService academicService;

    @Autowired
    private FacultyService facultyService;

    @Autowired
    private AttendanceService attendanceService;

    private Faculty getLoggedFaculty(UserDetails userDetails) {
        return facultyRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Faculty profile not found"));
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Faculty faculty = getLoggedFaculty(userDetails);
        model.addAttribute("faculty", faculty);
        // Load statistics for this faculty's department
        long studentCount = studentRepository.findByDepartmentId(faculty.getDepartment().getId()).size();
        model.addAttribute("studentCount", studentCount);
        model.addAttribute("announcements", academicService.getAllAnnouncements());
        return "faculty/dashboard";
    }

    @GetMapping("/attendance")
    public String attendanceForm(@AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam(value = "subjectId", required = false) Long subjectId,
                                 @RequestParam(value = "semester", required = false) Integer semester,
                                 Model model) {
        Faculty faculty = getLoggedFaculty(userDetails);
        
        // Find subjects belonging to department
        List<Course> courses = academicService.getCoursesByDepartment(faculty.getDepartment().getId());
        List<Subject> subjects = new ArrayList<>();
        for (Course c : courses) {
            subjects.addAll(c.getSubjects());
        }

        model.addAttribute("subjects", subjects);
        model.addAttribute("selectedSubjectId", subjectId);
        model.addAttribute("selectedSemester", semester);

        if (subjectId != null && semester != null) {
            List<Student> students = studentRepository.findByDepartmentIdAndCurrentSemester(
                    faculty.getDepartment().getId(), semester);
            
            List<AttendanceDto> attendanceList = new ArrayList<>();
            for (Student s : students) {
                AttendanceDto dto = new AttendanceDto(s.getId(), s.getName(), s.getRollNumber(), "PRESENT", LocalDate.now());
                attendanceList.add(dto);
            }
            model.addAttribute("studentsList", attendanceList);
        }

        return "faculty/attendance";
    }

    @PostMapping("/attendance/save")
    public String saveAttendance(@RequestParam("subjectId") Long subjectId,
                                 @RequestParam("date") String dateStr,
                                 @ModelAttribute("attendanceForm") AttendanceFormWrapper formWrapper) {
        LocalDate date = LocalDate.parse(dateStr);
        attendanceService.saveAttendanceList(subjectId, date, formWrapper.getAttendanceList());
        return "redirect:/faculty/attendance?saved=true";
    }

    @GetMapping("/marks")
    public String marksForm(@AuthenticationPrincipal UserDetails userDetails,
                            @RequestParam(value = "subjectId", required = false) Long subjectId,
                            @RequestParam(value = "semester", required = false) Integer semester,
                            Model model) {
        Faculty faculty = getLoggedFaculty(userDetails);
        List<Course> courses = academicService.getCoursesByDepartment(faculty.getDepartment().getId());
        List<Subject> subjects = new ArrayList<>();
        for (Course c : courses) {
            subjects.addAll(c.getSubjects());
        }

        model.addAttribute("subjects", subjects);
        model.addAttribute("selectedSubjectId", subjectId);
        model.addAttribute("selectedSemester", semester);

        if (subjectId != null && semester != null) {
            List<Student> students = studentRepository.findByDepartmentIdAndCurrentSemester(
                    faculty.getDepartment().getId(), semester);
            model.addAttribute("students", students);
        }
        return "faculty/marks";
    }

    @PostMapping("/marks/save")
    public String saveMarks(@RequestParam("studentId") Long studentId,
                            @RequestParam("subjectId") Long subjectId,
                            @RequestParam("examType") String examType,
                            @RequestParam("marksObtained") Double marksObtained,
                            @RequestParam("maxMarks") Double maxMarks) {
        facultyService.uploadMarks(studentId, subjectId, examType, marksObtained, maxMarks);
        return "redirect:/faculty/marks?saved=true&subjectId=" + subjectId + "&semester=1";
    }

    @GetMapping("/announcements")
    public String announcementsForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Faculty faculty = getLoggedFaculty(userDetails);
        model.addAttribute("announcements", academicService.getAllAnnouncements());
        model.addAttribute("announcementForm", new Announcement());
        return "faculty/announcements";
    }

    @PostMapping("/announcements/save")
    public String saveAnnouncement(@AuthenticationPrincipal UserDetails userDetails,
                                   @ModelAttribute("announcementForm") Announcement announcement) {
        Faculty faculty = getLoggedFaculty(userDetails);
        announcement.setAuthorName(faculty.getName());
        announcement.setDepartment(faculty.getDepartment());
        academicService.saveAnnouncement(announcement);
        return "redirect:/faculty/announcements?saved=true";
    }

    // Helper static class to handle list binding in Thymeleaf
    public static class AttendanceFormWrapper {
        private List<AttendanceDto> attendanceList = new ArrayList<>();

        public List<AttendanceDto> getAttendanceList() {
            return attendanceList;
        }

        public void setAttendanceList(List<AttendanceDto> attendanceList) {
            this.attendanceList = attendanceList;
        }
    }
}

