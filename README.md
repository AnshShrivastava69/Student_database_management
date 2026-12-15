[README.md](https://github.com/user-attachments/files/36369291/README.md)
# 🎓 Student Database Management System

A role-based college portal built with **Spring Boot** and **Thymeleaf**. Admins manage the academic structure and approve accounts, faculty record attendance and marks, and students track their own performance, placement eligibility and report cards.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen)
![Spring Security](https://img.shields.io/badge/Spring-Security-6DB33F)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-Server%20Rendered-005F0F)
![DB](https://img.shields.io/badge/DB-H2%20%7C%20MySQL-blue)
![Tailwind](https://img.shields.io/badge/UI-Tailwind%20CSS-38BDF8)

## ✨ Features

### 👤 Student
- 📊 **Performance dashboard** with attendance, marks and GPA (Chart.js charts)
- 🧮 **Placement eligibility checker**: minimum 75% attendance, 60% average marks, no backlogs
- 🏅 **Achievement badges**: *Attendance Champion* (≥95%), *Academic Scholar* (≥85%), *Consistent Performer*
- 📄 **Downloadable PDF report card** (OpenPDF)
- 🔳 **QR code** on the profile for ID verification (ZXing)
- 🧾 **SGPA/CGPA calculator** with add-and-remove subject rows
- ✏️ Profile view and update

### 🧑‍🏫 Faculty
- ✅ Mark **attendance** per subject and date
- 📝 Enter **marks** (Mid-Term 1, Mid-Term 2, Semester)
- 📢 Post **announcements**, optionally scoped to a department

### 🛡️ Admin
- ✔️ **Approve** newly registered students and faculty
- 🏛️ CRUD for **departments, courses, subjects**, students and faculty
- 📈 Overview dashboard

### 🔐 Platform
- Form login with **BCrypt**-hashed passwords
- **Role-based access** (`/admin/**`, `/faculty/**`, `/student/**`)
- Self-registration with an **admin approval** step
- Bean validation and a global exception handler with custom 404 and 500 pages
- 🌗 Light and dark theme toggle

## 🧰 Tech Stack

| Layer       | Technology |
|-------------|------------|
| Language    | Java 17 |
| Framework   | Spring Boot 4.1.0 (Web MVC, Data JPA, Security, Validation) |
| Templating  | Thymeleaf + Thymeleaf Spring Security extras |
| Database    | H2 in-memory (default), MySQL (optional) |
| Frontend    | Tailwind CSS (CDN), Chart.js, Font Awesome |
| PDF / QR    | OpenPDF 1.3.39, ZXing 3.5.3 |
| Build       | Maven (wrapper included), Lombok |

## 🏗️ Architecture

Layered structure under `com.ansh.student_database`:

```
controller/   → Admin, Faculty, Student, Auth, Dashboard
service/      → Student, Faculty, Admin, Academic, Attendance,
                PdfReport, QrCode, CustomUserDetails
repository/   → Spring Data JPA repositories
entity/       → Admin, Faculty, Student, Department, Course, Subject,
                Attendance, Marks, Announcement, Assignment, Submission
dto/ mapper/  → DTOs and DtoMapper
config/       → SecurityConfig, SetupDataLoader (demo data seeding)
exception/    → GlobalExceptionHandler, ResourceNotFoundException
```

Templates live in `src/main/resources/templates/` (`admin/`, `faculty/`, `student/`, `auth/`, `error/`, `layout/`).

## ✅ Prerequisites

- **JDK 17** or newer
- Maven is optional, the included wrapper (`mvnw`) is enough
- MySQL is only needed if you switch off the default H2 database

## 🚀 Getting Started

```bash
git clone https://github.com/<your-username>/Student_database.git
cd Student_database

# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Open **http://localhost:8081** and log in with one of the demo accounts below.

### 🔑 Demo accounts

The app seeds sample data on first start (departments, courses, subjects, attendance, marks and announcements).

| Role    | Email              | Password     |
|---------|--------------------|--------------|
| Admin   | `admin@sms.com`    | `admin123`   |
| Faculty | `faculty@sms.com`  | `faculty123` |
| Student | `student@sms.com`  | `student123` |

A second student, `grace@sms.com` / `grace123`, is seeded as **pending approval**. Log in as admin and approve it to see the approval flow.

> ⚠️ These are demo credentials only. Change or remove them before any real deployment.

### 🗄️ H2 console

With the default in-memory database, the console is at **http://localhost:8081/h2-console**.

| Field    | Value |
|----------|-------|
| JDBC URL | `jdbc:h2:mem:smsdb` |
| User     | `sa` |
| Password | `password` |

### 🐬 Switching to MySQL

In `src/main/resources/application.yml`, comment out the H2 datasource and dialect, then uncomment the MySQL block:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/sms_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
    username: root
    password: your_mysql_password
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    database-platform: org.hibernate.dialect.MySQLDialect
```

## 🧪 Build and test

```bash
./mvnw test
./mvnw clean package
java -jar target/Student_database-0.0.1-SNAPSHOT.jar
```

## 🔒 Role access

| Path prefix  | Role      |
|--------------|-----------|
| `/admin/**`  | `ADMIN`   |
| `/faculty/**`| `FACULTY` |
| `/student/**`| `STUDENT` |
| `/login`, `/register`, `/forgot-password` | Public |

## ⚠️ Known limitations

This is a college project, so a few parts are simplified:

- **Forgot password** is simulated: it checks that the email exists but sends no email.
- **CGPA** currently equals the current-semester GPA.
- The **QR code** encodes a placeholder URL (`college-portal.edu/verify/student?...`), and there is no verification endpoint yet.
- `Assignment` and `Submission` entities exist, but there is no UI or API for them yet.
- The **H2 console** is open to everyone. Keep it for development and disable it in production.
- Student and faculty emails are checked for uniqueness at registration, but admin emails are not.

## 🗺️ Roadmap

- [ ] Real password reset by email
- [ ] Assignments and submissions workflow
- [ ] Cumulative CGPA across semesters
- [ ] QR verification endpoint
- [ ] Automated tests for services and controllers

## 👤 Author

**Ansh** (Anshman Shrivastava)
