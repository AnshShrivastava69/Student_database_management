package com.ansh.student_database.controller;

import com.ansh.student_database.dto.UserRegisterDto;
import com.ansh.student_database.entity.Department;
import com.ansh.student_database.entity.Faculty;
import com.ansh.student_database.entity.Student;
import com.ansh.student_database.repository.DepartmentRepository;
import com.ansh.student_database.repository.FacultyRepository;
import com.ansh.student_database.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegisterDto());
        model.addAttribute("departments", departmentRepository.findAll());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegisterDto registrationDto,
                               BindingResult result,
                               Model model) {
        
        // Validate emails across all three tables
        if (studentRepository.findByEmail(registrationDto.getEmail()).isPresent() ||
            facultyRepository.findByEmail(registrationDto.getEmail()).isPresent()) {
            result.rejectValue("email", "error.user", "An account already exists with this email address.");
        }

        if (result.hasErrors()) {
            model.addAttribute("departments", departmentRepository.findAll());
            return "auth/register";
        }

        Department department = departmentRepository.findById(registrationDto.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        if ("STUDENT".equalsIgnoreCase(registrationDto.getRole())) {
            Student student = Student.builder()
                    .name(registrationDto.getName())
                    .email(registrationDto.getEmail())
                    .password(passwordEncoder.encode(registrationDto.getPassword()))
                    .rollNumber(registrationDto.getRollNumber())
                    .enrollmentNumber(registrationDto.getEnrollmentNumber())
                    .department(department)
                    .currentSemester(registrationDto.getCurrentSemester() != null ? registrationDto.getCurrentSemester() : 1)
                    .isApproved(false)
                    .build();
            studentRepository.save(student);
        } else if ("FACULTY".equalsIgnoreCase(registrationDto.getRole())) {
            Faculty faculty = Faculty.builder()
                    .name(registrationDto.getName())
                    .email(registrationDto.getEmail())
                    .password(passwordEncoder.encode(registrationDto.getPassword()))
                    .department(department)
                    .designation(registrationDto.getDesignation())
                    .contact(registrationDto.getContact())
                    .isApproved(false)
                    .build();
            facultyRepository.save(faculty);
        }

        return "redirect:/login?registered=true";
    }

    @GetMapping("/forgot-password")
    public String forgotPassword() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, Model model) {
        // Simulate email verification and reset token generation
        boolean exists = studentRepository.findByEmail(email).isPresent() ||
                         facultyRepository.findByEmail(email).isPresent();
        
        if (exists) {
            model.addAttribute("success", "Password reset instructions have been sent to your email.");
        } else {
            model.addAttribute("error", "No account registered with this email address.");
        }
        return "auth/forgot-password";
    }
}

