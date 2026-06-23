package com.hospital.hms.controller;

import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.Patient;
import com.hospital.hms.model.Prescription;
import com.hospital.hms.model.User;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.PatientRepository;
import com.hospital.hms.repository.PrescriptionRepository;
import com.hospital.hms.repository.UserRepository;
import com.hospital.hms.service.AppointmentService;
import com.hospital.hms.service.DoctorService;
import com.hospital.hms.service.PdfService;
import com.hospital.hms.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {
    private final AppointmentService appointmentService;
    private final DoctorService doctorService;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final PdfService pdfService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        try {
            User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
            Patient patient = getOrCreatePatient(user);
            
            model.addAttribute("patient", patient);
            model.addAttribute("user", user);
            model.addAttribute("appointments", appointmentService.getAppointmentsByPatient(patient.getId()));
            model.addAttribute("doctors", doctorService.getAllDoctors());
            return "patient/dashboard";
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/medical-records")
    public String viewMedicalRecords(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Patient patient = getOrCreatePatient(user);
        model.addAttribute("patient", patient);
        model.addAttribute("user", user);
        return "patient/medical-records";
    }

    @GetMapping("/prescriptions")
    public String viewPrescriptions(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Patient patient = getOrCreatePatient(user);
        model.addAttribute("prescriptions", prescriptionRepository.findByPatientId(patient.getId()));
        return "patient/prescriptions";
    }

    @GetMapping("/prescriptions/download/{id}")
    @ResponseBody
    public org.springframework.http.ResponseEntity<byte[]> downloadPrescription(@PathVariable Integer id) {
        try {
            Prescription prescription = prescriptionRepository.findById(id).orElseThrow();
            Appointment appointment = appointmentService.getAppointmentWithNamesById(prescription.getAppointmentId());
            
            if (appointment == null) {
                return org.springframework.http.ResponseEntity.notFound().build();
            }
            
            byte[] pdfBytes = pdfService.generatePrescription(prescription, appointment);
            if (pdfBytes != null) {
                org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
                headers.setContentType(org.springframework.http.MediaType.APPLICATION_PDF);
                headers.setContentDisposition(org.springframework.http.ContentDisposition.attachment()
                    .filename("prescription_" + id + ".pdf")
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

    @PostMapping("/book-appointment")
    public String bookAppointment(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam Integer doctorId,
                                @RequestParam String date,
                                @RequestParam String time,
                                @RequestParam String reason) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Patient patient = getOrCreatePatient(user);

        Appointment appointment = new Appointment();
        appointment.setPatientId(patient.getId());
        appointment.setDoctorId(doctorId);
        appointment.setAppointmentDate(LocalDate.parse(date));
        appointment.setAppointmentTime(LocalTime.parse(time));
        appointment.setStatus(Appointment.Status.PENDING);
        appointment.setReason(reason);

        appointmentService.saveAppointment(appointment);
        return "redirect:/patient/dashboard?booked";
    }

    @GetMapping("/profile")
    public String editProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Patient patient = getOrCreatePatient(user);
        model.addAttribute("user", user);
        model.addAttribute("patient", patient);
        return "patient/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                               @ModelAttribute User updatedUser,
                               @ModelAttribute Patient updatedPatient) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Patient patient = getOrCreatePatient(user);

        user.setFullName(updatedUser.getFullName());
        user.setEmail(updatedUser.getEmail());
        user.setPhone(updatedUser.getPhone());
        userRepository.save(user);

        patient.setUserId(user.getId()); // Ensure userId is preserved
        patient.setDob(updatedPatient.getDob());
        patient.setGender(updatedPatient.getGender());
        patient.setBloodGroup(updatedPatient.getBloodGroup());
        patient.setAddress(updatedPatient.getAddress());
        patient.setMedicalHistory(updatedPatient.getMedicalHistory());
        patientRepository.save(patient);

        return "redirect:/patient/dashboard?profileUpdated";
    }

    private Patient getOrCreatePatient(User user) {
        return patientRepository.findByUserId(user.getId())
            .orElseGet(() -> {
                Patient newPatient = new Patient();
                newPatient.setUserId(user.getId());
                return patientRepository.save(newPatient);
            });
    }
}
