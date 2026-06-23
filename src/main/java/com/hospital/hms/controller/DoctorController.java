package com.hospital.hms.controller;

import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.Doctor;
import com.hospital.hms.model.Patient;
import com.hospital.hms.model.Prescription;
import com.hospital.hms.model.User;
import com.hospital.hms.repository.AppointmentRepository;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.PatientRepository;
import com.hospital.hms.repository.PrescriptionRepository;
import com.hospital.hms.repository.UserRepository;
import com.hospital.hms.service.AppointmentService;
import com.hospital.hms.service.UserService;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {
    private final AppointmentService appointmentService;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final UserService userService;

    @Data
    @Builder
    public static class ScheduleDay {
        private String dayName;
        private String dayOfMonth;
        private String fullDate;
        private long appointmentCount;
        private boolean isToday;
        private boolean isSelected;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Doctor doctor = doctorRepository.findByUserId(user.getId()).orElseThrow();
        model.addAttribute("appointments", appointmentService.getAppointmentsByDoctor(doctor.getId()));
        model.addAttribute("doctor", doctor);
        return "doctor/dashboard";
    }

    @GetMapping("/patients")
    public String myPatients(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Doctor doctor = doctorRepository.findByUserId(user.getId()).orElseThrow();
        model.addAttribute("patients", appointmentService.getUniquePatientsByDoctor(doctor.getId()));
        return "doctor/patients";
    }

    @GetMapping("/schedule")
    public String mySchedule(@AuthenticationPrincipal UserDetails userDetails, 
                            @RequestParam(required = false) String date,
                            Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Doctor doctor = doctorRepository.findByUserId(user.getId()).orElseThrow();
        List<Appointment> allAppointments = appointmentService.getAppointmentsByDoctor(doctor.getId());
        
        LocalDate selectedDate = (date != null) ? LocalDate.parse(date) : LocalDate.now();
        
        List<ScheduleDay> weekSchedule = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 7; i++) {
            LocalDate d = today.plusDays(i);
            long count = allAppointments.stream()
                    .filter(a -> a.getAppointmentDate().equals(d))
                    .count();
            
            weekSchedule.add(ScheduleDay.builder()
                    .dayName(d.getDayOfWeek().name().substring(0, 3))
                    .dayOfMonth(String.valueOf(d.getDayOfMonth()))
                    .fullDate(d.toString())
                    .appointmentCount(count)
                    .isToday(d.equals(today))
                    .isSelected(d.equals(selectedDate))
                    .build());
        }

        List<Appointment> filteredAppointments = allAppointments.stream()
                .filter(a -> a.getAppointmentDate().equals(selectedDate))
                .collect(Collectors.toList());

        model.addAttribute("weekSchedule", weekSchedule);
        model.addAttribute("appointments", filteredAppointments);
        model.addAttribute("selectedDateLabel", selectedDate.toString());
        return "doctor/schedule";
    }

    @GetMapping("/prescribe/{appointmentId}")
    public String prescribe(@PathVariable Integer appointmentId, Model model) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow();
        Patient patient = patientRepository.findById(appointment.getPatientId()).orElseThrow();
        
        model.addAttribute("appointmentId", appointmentId);
        model.addAttribute("prescription", new Prescription());
        model.addAttribute("medicalHistory", patient.getMedicalHistory());
        return "doctor/prescription";
    }

    @PostMapping("/prescription/save")
    public String savePrescription(@AuthenticationPrincipal UserDetails userDetails,
                                 @ModelAttribute Prescription prescription) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Doctor doctor = doctorRepository.findByUserId(user.getId()).orElseThrow();
        
        Appointment appointment = appointmentRepository.findById(prescription.getAppointmentId()).orElseThrow();
        
        prescription.setDoctorId(doctor.getId());
        prescription.setPatientId(appointment.getPatientId());
        prescription.setDate(LocalDateTime.now());
        
        prescriptionRepository.save(prescription);
        
        // Update Patient's Medical History
        Patient patient = patientRepository.findById(appointment.getPatientId()).orElseThrow();
        String currentHistory = patient.getMedicalHistory() != null ? patient.getMedicalHistory() : "";
        String newEntry = "\n[" + LocalDate.now() + "] " + prescription.getDiagnosis();
        patient.setMedicalHistory(currentHistory + newEntry);
        patientRepository.save(patient);
        
        appointment.setStatus(Appointment.Status.APPROVED); 
        appointmentRepository.save(appointment);
        
        return "redirect:/doctor/dashboard?prescribed";
    }

    @GetMapping("/settings")
    public String settings(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Doctor doctor = doctorRepository.findByUserId(user.getId()).orElseThrow();
        model.addAttribute("user", user);
        model.addAttribute("doctor", doctor);
        return "doctor/settings";
    }

    @PostMapping("/settings/update")
    public String updateSettings(@AuthenticationPrincipal UserDetails userDetails,
                                @ModelAttribute User updatedUser,
                                @ModelAttribute Doctor updatedDoctor) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Doctor doctor = doctorRepository.findByUserId(user.getId()).orElseThrow();

        user.setFullName(updatedUser.getFullName());
        user.setEmail(updatedUser.getEmail());
        user.setPhone(updatedUser.getPhone());
        userRepository.save(user);

        doctor.setSpecialization(updatedDoctor.getSpecialization());
        doctor.setExperience(updatedDoctor.getExperience());
        doctor.setConsultationFee(updatedDoctor.getConsultationFee());
        doctor.setAvailabilityStatus(updatedDoctor.getAvailabilityStatus());
        doctorRepository.save(doctor);

        return "redirect:/doctor/dashboard?settingsUpdated";
    }
}
