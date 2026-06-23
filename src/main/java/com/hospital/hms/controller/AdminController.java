package com.hospital.hms.controller;

import com.hospital.hms.model.Doctor;
import com.hospital.hms.model.Receptionist;
import com.hospital.hms.model.User;
import com.hospital.hms.repository.*;
import com.hospital.hms.service.AppointmentService;
import com.hospital.hms.service.DoctorService;
import com.hospital.hms.service.ReceptionistService;
import com.hospital.hms.service.PatientService;
import com.hospital.hms.service.PdfService;
import com.hospital.hms.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;


@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final UserService userService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final PatientRepository patientRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final ReceptionistRepository receptionistRepository;
    private final ReceptionistService receptionistService;
    private final PatientService patientService;
    private final PdfService pdfService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("doctorCount", userService.countByRole(User.Role.DOCTOR));
        model.addAttribute("patientCount", userService.countByRole(User.Role.PATIENT));
        model.addAttribute("receptionistCount", userService.countByRole(User.Role.RECEPTIONIST));
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        return "admin/dashboard";
    }

    @GetMapping("/export-appointments")
    public void exportAppointments(HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=appointments_report.pdf");
        pdfService.generateAppointmentReport(appointmentService.getAllAppointments(), response.getOutputStream());
    }

    // --- Doctor Management ---
    @GetMapping("/doctors")
    public String manageDoctors(Model model) {
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "admin/doctors";
    }

    @GetMapping("/doctors/add")
    public String addDoctorForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        model.addAttribute("user", new User());
        model.addAttribute("departments", departmentRepository.findAll());
        return "admin/doctor-form";
    }

    @GetMapping("/doctors/edit/{id}")
    public String editDoctorForm(@PathVariable Integer id, Model model) {
        Doctor doctor = doctorRepository.findById(id).orElseThrow();
        User user = userRepository.findById(doctor.getUserId()).orElseThrow();
        model.addAttribute("doctor", doctor);
        model.addAttribute("user", user);
        model.addAttribute("departments", departmentRepository.findAll());
        return "admin/doctor-form";
    }

    @PostMapping("/doctors/save")
    public String saveDoctor(@ModelAttribute User user, @ModelAttribute Doctor doctor) {
        if (doctor.getId() != null) {
            // Updating existing doctor
            User existingUser = userRepository.findById(doctor.getUserId()).orElseThrow();
            existingUser.setFullName(user.getFullName());
            existingUser.setEmail(user.getEmail());
            existingUser.setPhone(user.getPhone());
            userRepository.save(existingUser);
            
            doctorService.saveDoctor(doctor);
        } else {
            // New doctor
            user.setRole(User.Role.DOCTOR);
            User savedUser = userService.registerUser(user);
            doctor.setUserId(savedUser.getId());
            doctorService.saveDoctor(doctor);
        }
        return "redirect:/admin/doctors?success";
    }

    @GetMapping("/doctors/delete/{id}")
    public String deleteDoctor(@PathVariable Integer id) {
        doctorRepository.deleteById(id);
        return "redirect:/admin/doctors?deleted";
    }

    // --- Receptionist Management ---
    @GetMapping("/receptionists")
    public String manageReceptionists(Model model) {
        model.addAttribute("receptionists", receptionistService.getAllReceptionists());
        return "admin/receptionists";
    }

    @GetMapping("/receptionists/add")
    public String addReceptionistForm(Model model) {
        model.addAttribute("receptionist", new Receptionist());
        model.addAttribute("user", new User());
        return "admin/receptionist-form";
    }

    @GetMapping("/receptionists/edit/{id}")
    public String editReceptionistForm(@PathVariable Integer id, Model model) {
        Receptionist receptionist = receptionistRepository.findById(id).orElseThrow();
        User user = userRepository.findById(receptionist.getUserId()).orElseThrow();
        model.addAttribute("receptionist", receptionist);
        model.addAttribute("user", user);
        return "admin/receptionist-form";
    }

    @PostMapping("/receptionists/save")
    public String saveReceptionist(@ModelAttribute User user, @ModelAttribute Receptionist receptionist) {
        if (receptionist.getId() != null) {
            // Updating existing receptionist
            User existingUser = userRepository.findById(receptionist.getUserId()).orElseThrow();
            existingUser.setFullName(user.getFullName());
            existingUser.setEmail(user.getEmail());
            existingUser.setPhone(user.getPhone());
            userRepository.save(existingUser);
            
            receptionistRepository.save(receptionist);
        } else {
            // New receptionist
            user.setRole(User.Role.RECEPTIONIST);
            User savedUser = userService.registerUser(user);
            receptionist.setUserId(savedUser.getId());
            receptionistRepository.save(receptionist);
        }
        return "redirect:/admin/receptionists?success";
    }

    @GetMapping("/receptionists/delete/{id}")
    public String deleteReceptionist(@PathVariable Integer id) {
        receptionistRepository.deleteById(id);
        return "redirect:/admin/receptionists?deleted";
    }

    // --- Patient Management ---
    @GetMapping("/patients")
    public String managePatients(Model model) {
        model.addAttribute("patients", patientService.getAllPatients());
        return "admin/patients";
    }

    @GetMapping("/patients/delete/{id}")
    public String deletePatient(@PathVariable Integer id) {
        patientRepository.deleteById(id);
        return "redirect:/admin/patients?deleted";
    }

    // --- Appointment Management ---
    @GetMapping("/appointments")
    public String manageAppointments(Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        return "admin/appointments";
    }

    @PostMapping("/appointments/update-status")
    public String updateAppointmentStatus(@RequestParam Integer id, @RequestParam String status) {
        appointmentService.updateStatus(id, com.hospital.hms.model.Appointment.Status.valueOf(status));
        return "redirect:/admin/appointments?success";
    }

    // --- Department Management ---
    @GetMapping("/departments")
    public String manageDepartments(Model model) {
        model.addAttribute("departments", departmentRepository.findAll());
        return "admin/departments";
    }

    @PostMapping("/departments/save")
    public String saveDepartment(@RequestParam String name, @RequestParam String description) {
        com.hospital.hms.model.Department dept = new com.hospital.hms.model.Department();
        dept.setName(name);
        dept.setDescription(description);
        departmentRepository.save(dept);
        return "redirect:/admin/departments?success";
    }

    @GetMapping("/analytics")
    public String analytics(Model model) {
        model.addAttribute("appointmentStats", new int[]{12, 19, 3, 5, 2, 3, 7});
        model.addAttribute("revenueStats", new int[]{5000, 7000, 4000, 8000, 6000, 9000, 11000});
        return "admin/analytics";
    }
}
