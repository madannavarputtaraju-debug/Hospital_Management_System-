package com.hospital.hms.controller;

import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.Patient;
import com.hospital.hms.model.User;
import com.hospital.hms.repository.PatientRepository;
import com.hospital.hms.repository.UserRepository;
import com.hospital.hms.service.AppointmentService;
import com.hospital.hms.service.DoctorService;
import com.hospital.hms.service.PatientService;
import com.hospital.hms.service.PdfService;
import com.hospital.hms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/receptionist")
@RequiredArgsConstructor
public class ReceptionistController {
    private final AppointmentService appointmentService;
    private final DoctorService doctorService;
    private final PatientRepository patientRepository;
    private final PatientService patientService;
    private final UserRepository userRepository;
    private final UserService userService;
    private final PdfService pdfService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        var appointments = appointmentService.getAllAppointments();
        model.addAttribute("appointments", appointments);
        model.addAttribute("doctors", doctorService.getAllDoctors());
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("pendingCount", appointments.stream().filter(a -> a.getStatus() != null && a.getStatus().name().equals("PENDING")).count());
        return "receptionist/dashboard";
    }

    @GetMapping("/patients")
    public String managePatients(Model model) {
        model.addAttribute("patients", patientService.getAllPatients());
        return "receptionist/patients";
    }

    @GetMapping("/appointments")
    public String manageAppointments(Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        return "receptionist/appointments";
    }

    @GetMapping("/billing")
    public String billing(Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "receptionist/billing";
    }

    @GetMapping("/generate-manual-bill")
    @ResponseBody
    public org.springframework.http.ResponseEntity<byte[]> generateManualBill(
            @RequestParam String patientName,
            @RequestParam String doctorName,
            @RequestParam String description,
            @RequestParam Double amount) {
        try {
            byte[] pdfBytes = pdfService.generateGenericInvoice(patientName, doctorName, description, amount);
            if (pdfBytes != null) {
                org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
                headers.setContentType(org.springframework.http.MediaType.APPLICATION_PDF);
                headers.setContentDisposition(org.springframework.http.ContentDisposition.attachment()
                    .filename("bill_" + System.currentTimeMillis() + ".pdf")
                    .build());
                headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
                headers.setPragma("public");
                return new org.springframework.http.ResponseEntity<>(pdfBytes, headers, org.springframework.http.HttpStatus.OK);
            }
            return org.springframework.http.ResponseEntity.internalServerError().build();
        } catch (Exception e) {
            e.printStackTrace();
            return org.springframework.http.ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/generate-bill/{id}")
    @ResponseBody
    public org.springframework.http.ResponseEntity<byte[]> generateBill(@PathVariable Integer id, @RequestParam(defaultValue = "500") Double amount) {
        try {
            Appointment appt = appointmentService.getAppointmentWithNamesById(id);
            if (appt == null) {
                return org.springframework.http.ResponseEntity.notFound().build();
            }
            
            byte[] pdfBytes = pdfService.generateInvoice(appt, amount);
            if (pdfBytes != null) {
                org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
                headers.setContentType(org.springframework.http.MediaType.APPLICATION_PDF);
                headers.setContentDisposition(org.springframework.http.ContentDisposition.attachment()
                    .filename("invoice_" + id + ".pdf")
                    .build());
                headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
                headers.setPragma("public");
                return new org.springframework.http.ResponseEntity<>(pdfBytes, headers, org.springframework.http.HttpStatus.OK);
            }
            return org.springframework.http.ResponseEntity.internalServerError().build();
        } catch (Exception e) {
            e.printStackTrace();
            return org.springframework.http.ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/register-patient")
    public String registerPatient(@RequestParam String fullName,
                                @RequestParam String username,
                                @RequestParam String email,
                                @RequestParam String phone,
                                @RequestParam String password) {
        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(password);
        user.setRole(User.Role.PATIENT);
        
        User savedUser = userRepository.save(user);
        
        Patient patient = new Patient();
        patient.setUserId(savedUser.getId());
        patientRepository.save(patient);
        
        return "redirect:/receptionist/dashboard?registered";
    }

    @PostMapping("/book-appointment")
    public String bookAppointment(@RequestParam Integer patientId,
                                @RequestParam Integer doctorId,
                                @RequestParam String date,
                                @RequestParam String time,
                                @RequestParam String reason) {
        Appointment appointment = new Appointment();
        appointment.setPatientId(patientId);
        appointment.setDoctorId(doctorId);
        appointment.setAppointmentDate(LocalDate.parse(date));
        appointment.setAppointmentTime(LocalTime.parse(time));
        appointment.setStatus(Appointment.Status.APPROVED); // Receptionist bookings are pre-approved
        appointment.setReason(reason);
        
        appointmentService.saveAppointment(appointment);
        return "redirect:/receptionist/dashboard?booked";
    }

    @PostMapping("/update-status")
    public String updateStatus(@RequestParam Integer id, @RequestParam Appointment.Status status) {
        appointmentService.updateStatus(id, status);
        return "redirect:/receptionist/dashboard";
    }
}
