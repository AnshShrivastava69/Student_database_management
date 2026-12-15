package com.ansh.student_database.mapper;

import com.ansh.student_database.dto.StudentDto;
import com.ansh.student_database.dto.FacultyDto;
import com.ansh.student_database.entity.Student;
import com.ansh.student_database.entity.Faculty;
import com.ansh.student_database.entity.Department;

public class DtoMapper {

    public static StudentDto toStudentDto(Student student) {
        if (student == null) return null;
        StudentDto dto = new StudentDto();
        dto.setId(student.getId());
        dto.setName(student.getName());
        dto.setEmail(student.getEmail());
        dto.setRollNumber(student.getRollNumber());
        dto.setEnrollmentNumber(student.getEnrollmentNumber());
        dto.setDepartmentId(student.getDepartment() != null ? student.getDepartment().getId() : null);
        dto.setCurrentSemester(student.getCurrentSemester());
        dto.setIsApproved(student.getIsApproved());
        return dto;
    }

    public static Student toStudentEntity(StudentDto dto, Department department) {
        if (dto == null) return null;
        Student student = new Student();
        student.setId(dto.getId());
        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
        student.setRollNumber(dto.getRollNumber());
        student.setEnrollmentNumber(dto.getEnrollmentNumber());
        student.setDepartment(department);
        student.setCurrentSemester(dto.getCurrentSemester());
        student.setIsApproved(dto.getIsApproved() != null ? dto.getIsApproved() : false);
        return student;
    }

    public static FacultyDto toFacultyDto(Faculty faculty) {
        if (faculty == null) return null;
        FacultyDto dto = new FacultyDto();
        dto.setId(faculty.getId());
        dto.setName(faculty.getName());
        dto.setEmail(faculty.getEmail());
        dto.setDepartmentId(faculty.getDepartment() != null ? faculty.getDepartment().getId() : null);
        dto.setDesignation(faculty.getDesignation());
        dto.setContact(faculty.getContact());
        dto.setIsApproved(faculty.getIsApproved());
        return dto;
    }

    public static Faculty toFacultyEntity(FacultyDto dto, Department department) {
        if (dto == null) return null;
        Faculty faculty = new Faculty();
        faculty.setId(dto.getId());
        faculty.setName(dto.getName());
        faculty.setEmail(dto.getEmail());
        faculty.setDepartment(department);
        faculty.setDesignation(dto.getDesignation());
        faculty.setContact(dto.getContact());
        faculty.setIsApproved(dto.getIsApproved() != null ? dto.getIsApproved() : false);
        return faculty;
    }
}

