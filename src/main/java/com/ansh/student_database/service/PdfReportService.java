package com.ansh.student_database.service;

import com.ansh.student_database.entity.Marks;
import com.ansh.student_database.entity.Student;
import com.ansh.student_database.entity.Subject;
import com.ansh.student_database.repository.MarksRepository;
import com.ansh.student_database.repository.SubjectRepository;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

@Service
public class PdfReportService {

    @Autowired
    private MarksRepository marksRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    public byte[] generateReportCardPdf(Student student, double attendancePercentage) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Font configurations
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, new Color(30, 41, 59));
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 12, new Color(100, 116, 139));
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(51, 65, 85));
            Font boldBodyFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(51, 65, 85));

            // Header Section
            Paragraph title = new Paragraph("STUDENT DATABASE MANAGEMENT SYSTEM", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(5);
            document.add(title);

            Paragraph subtitle = new Paragraph("Official Academic Report Card - " + LocalDate.now().getYear(), subtitleFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(25);
            document.add(subtitle);

            // Student Meta Information Table
            PdfPTable metaTable = new PdfPTable(2);
            metaTable.setWidthPercentage(100);
            metaTable.setSpacingAfter(20);
            
            addMetaCell(metaTable, "Student Name: " + student.getName(), boldBodyFont);
            addMetaCell(metaTable, "Roll Number: " + student.getRollNumber(), boldBodyFont);
            addMetaCell(metaTable, "Enrollment ID: " + student.getEnrollmentNumber(), boldBodyFont);
            addMetaCell(metaTable, "Department: " + student.getDepartment().getName(), boldBodyFont);
            addMetaCell(metaTable, "Current Semester: Semester " + student.getCurrentSemester(), boldBodyFont);
            addMetaCell(metaTable, "Overall Attendance: " + String.format("%.2f%%", attendancePercentage), boldBodyFont);
            
            document.add(metaTable);

            // Separator Line
            Paragraph line = new Paragraph("----------------------------------------------------------------------------------------------------------------------------------", subtitleFont);
            line.setSpacingAfter(15);
            document.add(line);

            // Marks Table Header
            PdfPTable marksTable = new PdfPTable(5);
            marksTable.setWidthPercentage(100);
            marksTable.setWidths(new float[]{3f, 1.5f, 1.5f, 1.5f, 1.5f});
            marksTable.setSpacingAfter(20);

            // Table Headers
            String[] headers = {"Subject Code & Name", "Exam Type", "Marks Obtained", "Maximum Marks", "Percentage"};
            for (String headerText : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(headerText, headerFont));
                cell.setBackgroundColor(new Color(30, 41, 59)); // Slate-800
                cell.setPadding(8);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                marksTable.addCell(cell);
            }

            // Fetch Marks
            List<Marks> marksList = marksRepository.findByStudentId(student.getId());
            double totalObtained = 0;
            double totalMax = 0;

            for (Marks mark : marksList) {
                // Subject name
                marksTable.addCell(new PdfPCell(new Phrase(mark.getSubject().getCode() + " - " + mark.getSubject().getName(), bodyFont)));
                // Exam type
                marksTable.addCell(new PdfPCell(new Phrase(mark.getExamType(), bodyFont)));
                // Marks obtained
                marksTable.addCell(new PdfPCell(new Phrase(String.valueOf(mark.getMarksObtained()), bodyFont)));
                // Max marks
                marksTable.addCell(new PdfPCell(new Phrase(String.valueOf(mark.getMaxMarks()), bodyFont)));
                // Percentage
                double pct = (mark.getMarksObtained() / mark.getMaxMarks()) * 100;
                marksTable.addCell(new PdfPCell(new Phrase(String.format("%.2f%%", pct), bodyFont)));

                totalObtained += mark.getMarksObtained();
                totalMax += mark.getMaxMarks();
            }

            document.add(marksTable);

            // Summary Section
            if (totalMax > 0) {
                double aggregatePct = (totalObtained / totalMax) * 100;
                
                PdfPTable summaryTable = new PdfPTable(2);
                summaryTable.setWidthPercentage(40);
                summaryTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
                
                summaryTable.addCell(new PdfPCell(new Phrase("Total Marks:", boldBodyFont)));
                summaryTable.addCell(new PdfPCell(new Phrase(totalObtained + " / " + totalMax, bodyFont)));
                
                summaryTable.addCell(new PdfPCell(new Phrase("Aggregate Grade:", boldBodyFont)));
                summaryTable.addCell(new PdfPCell(new Phrase(String.format("%.2f%%", aggregatePct), boldBodyFont)));

                document.add(summaryTable);
            } else {
                Paragraph noMarks = new Paragraph("No graded examinations found for this student.", boldBodyFont);
                noMarks.setAlignment(Element.ALIGN_CENTER);
                document.add(noMarks);
            }

            // Signatures and footer
            Paragraph footerSpace = new Paragraph("\n\n\n\n");
            document.add(footerSpace);

            PdfPTable sigTable = new PdfPTable(2);
            sigTable.setWidthPercentage(100);
            
            PdfPCell sig1 = new PdfPCell(new Phrase("________________________\nFaculty Coordinator", boldBodyFont));
            sig1.setBorder(Rectangle.NO_BORDER);
            sig1.setHorizontalAlignment(Element.ALIGN_LEFT);
            sigTable.addCell(sig1);

            PdfPCell sig2 = new PdfPCell(new Phrase("________________________\nController of Examinations", boldBodyFont));
            sig2.setBorder(Rectangle.NO_BORDER);
            sig2.setHorizontalAlignment(Element.ALIGN_RIGHT);
            sigTable.addCell(sig2);

            document.add(sigTable);

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Error writing PDF document", e);
        }
        
        return out.toByteArray();
    }

    private void addMetaCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(5);
        table.addCell(cell);
    }
}

