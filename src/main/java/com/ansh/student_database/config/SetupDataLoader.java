package com.ansh.student_database.config;

import com.ansh.student_database.entity.*;
import com.ansh.student_database.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class SetupDataLoader implements CommandLineRunner {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private MarksRepository marksRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (adminRepository.count() > 0) {
            return; // Already seeded
        }

        // 1. Seed Admin
        Admin admin = Admin.builder()
                .name("Super Admin")
                .email("admin@sms.com")
                .password(passwordEncoder.encode("admin123"))
                .contact("+1 555-0199")
                .build();
        adminRepository.save(admin);

        // 2. Seed Departments
        Department cseDept = Department.builder()
                .code("CSE")
                .name("Computer Science and Engineering")
                .build();
        departmentRepository.save(cseDept);

        Department eceDept = Department.builder()
                .code("ECE")
                .name("Electronics and Communication Engineering")
                .build();
        departmentRepository.save(eceDept);

        // 3. Seed Courses
        Course btechCse = Course.builder()
                .code("BTECH-CSE")
                .name("Bachelor of Technology (CSE)")
                .department(cseDept)
                .build();
        courseRepository.save(btechCse);

        Course mca = Course.builder()
                .code("MCA")
                .name("Master of Computer Applications")
                .department(cseDept)
                .build();
        courseRepository.save(mca);

        // 4. Seed Subjects
        Subject javaSub = Subject.builder()
                .code("CSE-101")
                .name("Programming in Java")
                .credits(4)
                .semester(1)
                .course(btechCse)
                .build();
        subjectRepository.save(javaSub);

        Subject dbmsSub = Subject.builder()
                .code("CSE-102")
                .name("Database Management Systems")
                .credits(3)
                .semester(1)
                .course(btechCse)
                .build();
        subjectRepository.save(dbmsSub);

        Subject dsSub = Subject.builder()
                .code("CSE-103")
                .name("Data Structures and Algorithms")
                .credits(4)
                .semester(1)
                .course(btechCse)
                .build();
        subjectRepository.save(dsSub);

        // 5. Seed Faculty
        Faculty faculty = Faculty.builder()
                .name("Dr. Alan Turing")
                .email("faculty@sms.com")
                .password(passwordEncoder.encode("faculty123"))
                .department(cseDept)
                .designation("Professor & Head")
                .contact("+1 555-0143")
                .isApproved(true)
                .build();
        facultyRepository.save(faculty);

        // 6. Seed Students (approved & pending)
        Student student = Student.builder()
                .name("Ada Lovelace")
                .email("student@sms.com")
                .password(passwordEncoder.encode("student123"))
                .rollNumber("CS-2026-001")
                .enrollmentNumber("ENR-88192026")
                .department(cseDept)
                .currentSemester(1)
                .isApproved(true)
                .badges("CONSISTENT_PERFORMER")
                .build();
        studentRepository.save(student);

        Student pendingStudent = Student.builder()
                .name("Grace Hopper")
                .email("grace@sms.com")
                .password(passwordEncoder.encode("grace123"))
                .rollNumber("CS-2026-002")
                .enrollmentNumber("ENR-88192027")
                .department(cseDept)
                .currentSemester(1)
                .isApproved(false)
                .build();
        studentRepository.save(pendingStudent);

        // 7. Seed Attendance (80% attendance rate: 4 PRESENT, 1 ABSENT per subject)
        Subject[] seededSubs = {javaSub, dbmsSub, dsSub};
        LocalDate today = LocalDate.now();
        
        for (Subject sub : seededSubs) {
            for (int i = 0; i < 5; i++) {
                Attendance att = Attendance.builder()
                        .student(student)
                        .subject(sub)
                        .date(today.minusDays(i + 1))
                        .status(i == 4 ? "ABSENT" : "PRESENT") // 4/5 present = 80%
                        .build();
                attendanceRepository.save(att);
            }
        }

        // 8. Seed Marks
        // Java
        marksRepository.save(Marks.builder().student(student).subject(javaSub).examType("MID_TERM_1").marksObtained(26.0).maxMarks(30.0).build());
        marksRepository.save(Marks.builder().student(student).subject(javaSub).examType("MID_TERM_2").marksObtained(28.0).maxMarks(30.0).build());
        marksRepository.save(Marks.builder().student(student).subject(javaSub).examType("SEMESTER").marksObtained(85.0).maxMarks(100.0).build());

        // DBMS
        marksRepository.save(Marks.builder().student(student).subject(dbmsSub).examType("MID_TERM_1").marksObtained(22.0).maxMarks(30.0).build());
        marksRepository.save(Marks.builder().student(student).subject(dbmsSub).examType("MID_TERM_2").marksObtained(24.0).maxMarks(30.0).build());
        marksRepository.save(Marks.builder().student(student).subject(dbmsSub).examType("SEMESTER").marksObtained(78.0).maxMarks(100.0).build());

        // DS
        marksRepository.save(Marks.builder().student(student).subject(dsSub).examType("MID_TERM_1").marksObtained(29.0).maxMarks(30.0).build());
        marksRepository.save(Marks.builder().student(student).subject(dsSub).examType("MID_TERM_2").marksObtained(27.0).maxMarks(30.0).build());
        marksRepository.save(Marks.builder().student(student).subject(dsSub).examType("SEMESTER").marksObtained(92.0).maxMarks(100.0).build());

        // 9. Seed Announcements
        announcementRepository.save(Announcement.builder()
                .title("Welcome to the New Academic Year")
                .content("We are thrilled to welcome all new students. Please ensure your profiles are fully updated and you attend the induction ceremony on Monday.")
                .createdDate(LocalDateTime.now().minusDays(5))
                .authorName("Super Admin")
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Mid-Semester Examinations Schedule")
                .content("The Mid-Semester-1 examinations will commence from the 1st week of next month. Timetables have been posted to your respective departments.")
                .createdDate(LocalDateTime.now().minusDays(2))
                .authorName("Dr. Alan Turing")
                .department(cseDept)
                .build());
    }
}

