package com.hospital.hms.service;

import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.Prescription;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

@Service
public class PdfService {

    public byte[] generatePrescription(Prescription prescription, Appointment appointment) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph head = new Paragraph("CAREPOINT HOSPITAL - PRESCRIPTION", headFont);
            head.setAlignment(Element.ALIGN_CENTER);
            document.add(head);
            document.add(new Paragraph("\n"));

            document.add(new Paragraph("Patient: " + appointment.getPatientName() + " (PAT-" + appointment.getPatientId() + ")"));
            document.add(new Paragraph("Doctor: " + appointment.getDoctorName() + " (DOC-" + appointment.getDoctorId() + ")"));
            document.add(new Paragraph("Date: " + appointment.getAppointmentDate()));
            document.add(new Paragraph("\nDIAGNOSIS:\n" + prescription.getDiagnosis()));
            document.add(new Paragraph("\nMEDICINES:\n" + prescription.getMedicines()));
            document.add(new Paragraph("\nINSTRUCTIONS:\n" + prescription.getInstructions()));

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void generateAppointmentReport(List<Appointment> appointments, OutputStream out) {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);
        document.open();

        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
        Paragraph head = new Paragraph("Hospital Appointments Report", headFont);
        head.setAlignment(Element.ALIGN_CENTER);
        document.add(head);
        document.add(new Paragraph("\n"));

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.addCell("ID");
        table.addCell("Patient");
        table.addCell("Doctor");
        table.addCell("Date");
        table.addCell("Status");

        for (Appointment appt : appointments) {
            table.addCell(appt.getId().toString());
            table.addCell("PAT-" + appt.getPatientId());
            table.addCell("DOC-" + appt.getDoctorId());
            table.addCell(appt.getAppointmentDate().toString());
            table.addCell(appt.getStatus().toString());
        }

        document.add(table);
        document.close();
    }

    public byte[] generateInvoice(Appointment appointment, double amount) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, Font.BOLD);
            Paragraph head = new Paragraph("CAREPOINT HOSPITAL - INVOICE", headFont);
            head.setAlignment(Element.ALIGN_CENTER);
            document.add(head);
            document.add(new Paragraph("\n----------------------------------------------------------------------------------------------------------------------------------\n"));

            document.add(new Paragraph("Invoice ID: INV-" + appointment.getId()));
            document.add(new Paragraph("Date: " + appointment.getAppointmentDate()));
            document.add(new Paragraph("Patient Name: " + appointment.getPatientName()));
            document.add(new Paragraph("Doctor Name: " + appointment.getDoctorName()));
            document.add(new Paragraph("\n"));

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.addCell("Description");
            table.addCell("Amount");

            table.addCell("Consultation Fee (" + appointment.getDoctorName() + ")");
            table.addCell("Rs. " + amount);
            table.addCell("Hospital Service Charges");
            table.addCell("Rs. 50.00");
            table.addCell("Total Amount");
            table.addCell("Rs. " + (amount + 50));

            document.add(table);
            document.add(new Paragraph("\n\nThank you for choosing CarePoint Hospital."));
            document.add(new Paragraph("This is a computer-generated invoice."));

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public byte[] generateGenericInvoice(String patientName, String doctorName, String description, double amount) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, Font.BOLD);
            Paragraph head = new Paragraph("CAREPOINT HOSPITAL - INVOICE", headFont);
            head.setAlignment(Element.ALIGN_CENTER);
            document.add(head);
            document.add(new Paragraph("\n----------------------------------------------------------------------------------------------------------------------------------\n"));

            document.add(new Paragraph("Invoice Date: " + java.time.LocalDate.now()));
            document.add(new Paragraph("Patient Name: " + patientName));
            if (doctorName != null && !doctorName.isEmpty()) {
                document.add(new Paragraph("Attending Doctor: " + doctorName));
            }
            document.add(new Paragraph("\n"));

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.addCell("Description");
            table.addCell("Amount");

            table.addCell(description);
            table.addCell("Rs. " + amount);
            table.addCell("Hospital Service Charges");
            table.addCell("Rs. 50.00");
            table.addCell("Total Amount");
            table.addCell("Rs. " + (amount + 50));

            document.add(table);
            document.add(new Paragraph("\n\nThank you for choosing CarePoint Hospital."));
            document.add(new Paragraph("This is a computer-generated invoice."));

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
