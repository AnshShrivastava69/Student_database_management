package com.ansh.student_database.service;

import com.ansh.student_database.entity.Announcement;
import com.ansh.student_database.entity.Course;
import com.ansh.student_database.entity.Department;
import com.ansh.student_database.entity.Subject;
import com.ansh.student_database.repository.AnnouncementRepository;
import com.ansh.student_database.repository.CourseRepository;
import com.ansh.student_database.repository.DepartmentRepository;
import com.ansh.student_database.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AcademicService {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    // Department operations
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Department saveDepartment(Department department) {
        return departmentRepository.save(department);
    }

    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    public void deleteDepartment(Long id) {
        departmentRepository.deleteById(id);
    }

    // Course operations
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public List<Course> getCoursesByDepartment(Long departmentId) {
        return courseRepository.findByDepartmentId(departmentId);
    }

    public Course saveCourse(Course course) {
        return courseRepository.save(course);
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
    }

    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }

    // Subject operations
    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public List<Subject> getSubjectsByCourse(Long courseId) {
        return subjectRepository.findByCourseId(courseId);
    }

    public List<Subject> getSubjectsByCourseAndSemester(Long courseId, Integer semester) {
        return subjectRepository.findByCourseIdAndSemester(courseId, semester);
    }

    public Subject saveSubject(Subject subject) {
        return subjectRepository.save(subject);
    }

    public Subject getSubjectById(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
    }

    public void deleteSubject(Long id) {
        subjectRepository.deleteById(id);
    }

    // Announcements
    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findByOrderByCreatedDateDesc();
    }

    public List<Announcement> getAnnouncementsForStudent(Long departmentId) {
        return announcementRepository.findGlobalAndByDepartmentId(departmentId);
    }

    public Announcement saveAnnouncement(Announcement announcement) {
        announcement.setCreatedDate(LocalDateTime.now());
        return announcementRepository.save(announcement);
    }
}

