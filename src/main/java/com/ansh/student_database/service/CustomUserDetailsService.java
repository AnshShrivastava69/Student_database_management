package com.ansh.student_database.service;

import com.ansh.student_database.entity.Admin;
import com.ansh.student_database.entity.Faculty;
import com.ansh.student_database.entity.Student;
import com.ansh.student_database.repository.AdminRepository;
import com.ansh.student_database.repository.FacultyRepository;
import com.ansh.student_database.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 1. Check Admin
        Optional<Admin> adminOpt = adminRepository.findByEmail(email);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            return new User(
                    admin.getEmail(),
                    admin.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
            );
        }

        // 2. Check Faculty
        Optional<Faculty> facultyOpt = facultyRepository.findByEmail(email);
        if (facultyOpt.isPresent()) {
            Faculty faculty = facultyOpt.get();
            if (!faculty.getIsApproved()) {
                throw new DisabledException("Your faculty account is pending admin approval.");
            }
            return new User(
                    faculty.getEmail(),
                    faculty.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_FACULTY"))
            );
        }

        // 3. Check Student
        Optional<Student> studentOpt = studentRepository.findByEmail(email);
        if (studentOpt.isPresent()) {
            Student student = studentOpt.get();
            if (!student.getIsApproved()) {
                throw new DisabledException("Your student account is pending admin approval.");
            }
            return new User(
                    student.getEmail(),
                    student.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_STUDENT"))
            );
        }

        throw new UsernameNotFoundException("User not found with email: " + email);
    }
}

