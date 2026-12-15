package com.ansh.student_database.controller;

import com.ansh.student_database.dto.FacultyDto;
import com.ansh.student_database.dto.StudentDto;
import com.ansh.student_database.entity.Course;
import com.ansh.student_database.entity.Department;
import com.ansh.student_database.entity.Subject;
import com.ansh.student_database.service.AdminService;
import com.ansh.student_database.service.AcademicService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AcademicService academicService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Map<String, Object> stats = adminService.getAdminDashboardStats();
        model.addAttribute("stats", stats);
        return "admin/dashboard";
    }

    // STUDENT MANAGEMENT
    @GetMapping("/students")
    public String studentsList(Model model) {
        model.addAttribute("students", adminService.getAllStudents());
        model.addAttribute("pendingStudents", adminService.getPendingStudents());
        model.addAttribute("departments", academicService.getAllDepartments());
        
        StudentDto formStudent = new StudentDto();
        formStudent.setCurrentSemester(1);
        model.addAttribute("studentForm", formStudent);
        return "admin/students";
    }

    @PostMapping("/students/approve/{id}")
    public String approveStudent(@PathVariable Long id) {
        adminService.approveStudent(id);
        return "redirect:/admin/students?approved=true";
    }

    @PostMapping("/students/save")
    public String saveStudent(@Valid @ModelAttribute("studentForm") StudentDto studentDto,
                              BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("students", adminService.getAllStudents());
            model.addAttribute("pendingStudents", adminService.getPendingStudents());
            model.addAttribute("departments", academicService.getAllDepartments());
            return "admin/students";
        }
        adminService.saveStudent(studentDto);
        return "redirect:/admin/students?saved=true";
    }

    @GetMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id) {
        adminService.deleteStudent(id);
        return "redirect:/admin/students?deleted=true";
    }

    // FACULTY MANAGEMENT
    @GetMapping("/faculty")
    public String facultyList(Model model) {
        model.addAttribute("faculties", adminService.getAllFaculty());
        model.addAttribute("pendingFaculties", adminService.getPendingFaculty());
        model.addAttribute("departments", academicService.getAllDepartments());
        model.addAttribute("facultyForm", new FacultyDto());
        return "admin/faculty";
    }

    @PostMapping("/faculty/approve/{id}")
    public String approveFaculty(@PathVariable Long id) {
        adminService.approveFaculty(id);
        return "redirect:/admin/faculty?approved=true";
    }

    @PostMapping("/faculty/save")
    public String saveFaculty(@Valid @ModelAttribute("facultyForm") FacultyDto facultyDto,
                              BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("faculties", adminService.getAllFaculty());
            model.addAttribute("pendingFaculties", adminService.getPendingFaculty());
            model.addAttribute("departments", academicService.getAllDepartments());
            return "admin/faculty";
        }
        adminService.saveFaculty(facultyDto);
        return "redirect:/admin/faculty?saved=true";
    }

    @GetMapping("/faculty/delete/{id}")
    public String deleteFaculty(@PathVariable Long id) {
        adminService.deleteFaculty(id);
        return "redirect:/admin/faculty?deleted=true";
    }

    // ACADEMICS: DEPARTMENTS
    @GetMapping("/departments")
    public String departmentsList(Model model) {
        model.addAttribute("departments", academicService.getAllDepartments());
        model.addAttribute("deptForm", new Department());
        return "admin/departments";
    }

    @PostMapping("/departments/save")
    public String saveDepartment(@ModelAttribute Department department) {
        academicService.saveDepartment(department);
        return "redirect:/admin/departments?saved=true";
    }

    @GetMapping("/departments/delete/{id}")
    public String deleteDepartment(@PathVariable Long id) {
        academicService.deleteDepartment(id);
        return "redirect:/admin/departments?deleted=true";
    }

    // ACADEMICS: COURSES
    @GetMapping("/courses")
    public String coursesList(Model model) {
        model.addAttribute("courses", academicService.getAllCourses());
        model.addAttribute("departments", academicService.getAllDepartments());
        model.addAttribute("courseForm", new Course());
        return "admin/courses";
    }

    @PostMapping("/courses/save")
    public String saveCourse(@ModelAttribute Course course) {
        academicService.saveCourse(course);
        return "redirect:/admin/courses?saved=true";
    }

    @GetMapping("/courses/delete/{id}")
    public String deleteCourse(@PathVariable Long id) {
        academicService.deleteCourse(id);
        return "redirect:/admin/courses?deleted=true";
    }

    // ACADEMICS: SUBJECTS
    @GetMapping("/subjects")
    public String subjectsList(Model model) {
        model.addAttribute("subjects", academicService.getAllSubjects());
        model.addAttribute("courses", academicService.getAllCourses());
        model.addAttribute("subjectForm", new Subject());
        return "admin/subjects";
    }

    @PostMapping("/subjects/save")
    public String saveSubject(@ModelAttribute Subject subject) {
        academicService.saveSubject(subject);
        return "redirect:/admin/subjects?saved=true";
    }

    @GetMapping("/subjects/delete/{id}")
    public String deleteSubject(@PathVariable Long id) {
        academicService.deleteSubject(id);
        return "redirect:/admin/subjects?deleted=true";
    }
}

