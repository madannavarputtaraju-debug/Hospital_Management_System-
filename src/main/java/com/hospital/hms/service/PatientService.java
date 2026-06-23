package com.hospital.hms.service;

import com.hospital.hms.model.Patient;
import com.hospital.hms.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;
    private final JdbcTemplate jdbcTemplate;

    public List<Patient> getAllPatients() {
        String sql = "SELECT p.*, u.full_name as fullName, u.email as email FROM patients p JOIN users u ON p.user_id = u.id";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Patient p = new Patient();
            p.setId(rs.getInt("id"));
            p.setUserId(rs.getInt("user_id"));
            p.setDob(rs.getDate("dob") != null ? rs.getDate("dob").toLocalDate() : null);
            p.setGender(rs.getString("gender"));
            p.setBloodGroup(rs.getString("blood_group"));
            p.setAddress(rs.getString("address"));
            p.setMedicalHistory(rs.getString("medical_history"));
            p.setFullName(rs.getString("fullName"));
            p.setEmail(rs.getString("email"));
            return p;
        });
    }

    public Optional<Patient> getPatientById(Integer id) {
        return patientRepository.findById(id);
    }

    public Patient savePatient(Patient patient) {
        return patientRepository.save(patient);
    }

    public void deletePatient(Integer id) {
        patientRepository.deleteById(id);
    }
}
