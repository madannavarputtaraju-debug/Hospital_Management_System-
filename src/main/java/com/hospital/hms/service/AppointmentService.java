package com.hospital.hms.service;

import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.Patient;
import com.hospital.hms.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final JdbcTemplate jdbcTemplate;

    public List<Appointment> getAppointmentsByPatient(Integer patientId) {
        String sql = "SELECT a.*, u.full_name as patientName, d_u.full_name as doctorName " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id JOIN users u ON p.user_id = u.id " +
                     "JOIN doctors d ON a.doctor_id = d.id JOIN users d_u ON d.user_id = d_u.id " +
                     "WHERE a.patient_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapAppointment(rs), patientId);
    }

    public List<Appointment> getAppointmentsByDoctor(Integer doctorId) {
        String sql = "SELECT a.*, u.full_name as patientName, d_u.full_name as doctorName " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id JOIN users u ON p.user_id = u.id " +
                     "JOIN doctors d ON a.doctor_id = d.id JOIN users d_u ON d.user_id = d_u.id " +
                     "WHERE a.doctor_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapAppointment(rs), doctorId);
    }

    public List<Appointment> getAllAppointments() {
        String sql = "SELECT a.*, u.full_name as patientName, d_u.full_name as doctorName " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id JOIN users u ON p.user_id = u.id " +
                     "JOIN doctors d ON a.doctor_id = d.id JOIN users d_u ON d.user_id = d_u.id";
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapAppointment(rs));
    }

    private Appointment mapAppointment(java.sql.ResultSet rs) throws java.sql.SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getInt("id"));
        a.setPatientId(rs.getInt("patient_id"));
        a.setDoctorId(rs.getInt("doctor_id"));
        
        java.sql.Date sqlDate = rs.getDate("appointment_date");
        if (sqlDate != null) a.setAppointmentDate(sqlDate.toLocalDate());
        
        java.sql.Time sqlTime = rs.getTime("appointment_time");
        if (sqlTime != null) a.setAppointmentTime(sqlTime.toLocalTime());
        
        String statusStr = rs.getString("status");
        if (statusStr != null) a.setStatus(Appointment.Status.valueOf(statusStr));
        
        a.setReason(rs.getString("reason"));
        
        java.sql.Timestamp sqlTimestamp = rs.getTimestamp("created_at");
        if (sqlTimestamp != null) a.setCreatedAt(sqlTimestamp.toLocalDateTime());
        
        a.setPatientName(rs.getString("patientName"));
        a.setDoctorName(rs.getString("doctorName"));
        return a;
    }

    public Appointment getAppointmentById(Integer id) {
        return appointmentRepository.findById(id).orElse(null);
    }

    public Appointment getAppointmentWithNamesById(Integer id) {
        String sql = "SELECT a.*, u.full_name as patientName, d_u.full_name as doctorName " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id JOIN users u ON p.user_id = u.id " +
                     "JOIN doctors d ON a.doctor_id = d.id JOIN users d_u ON d.user_id = d_u.id " +
                     "WHERE a.id = ?";
        List<Appointment> results = jdbcTemplate.query(sql, (rs, rowNum) -> mapAppointment(rs), id);
        return results.isEmpty() ? getAppointmentById(id) : results.get(0);
    }

    public Appointment saveAppointment(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }

    public List<Patient> getUniquePatientsByDoctor(Integer doctorId) {
        String sql = "SELECT DISTINCT p.*, u.full_name as fullName, u.email as email " +
                     "FROM patients p " +
                     "JOIN users u ON p.user_id = u.id " +
                     "JOIN appointments a ON a.patient_id = p.id " +
                     "WHERE a.doctor_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Patient p = new Patient();
            p.setId(rs.getInt("id"));
            p.setUserId(rs.getInt("user_id"));
            p.setDob(rs.getDate("dob") != null ? rs.getDate("dob").toLocalDate() : null);
            p.setGender(rs.getString("gender"));
            p.setBloodGroup(rs.getString("blood_group"));
            p.setAddress(rs.getString("address"));
            p.setFullName(rs.getString("fullName"));
            p.setEmail(rs.getString("email"));
            return p;
        }, doctorId);
    }

    public void updateStatus(Integer id, Appointment.Status status) {
        appointmentRepository.findById(id).ifPresent(a -> {
            a.setStatus(status);
            appointmentRepository.save(a);
        });
    }
}
