package com.hospital.hms.service;

import com.hospital.hms.model.Doctor;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final JdbcTemplate jdbcTemplate;

    public List<Doctor> getAllDoctors() {
        String sql = "SELECT d.*, u.full_name as doctorName FROM doctors d JOIN users u ON d.user_id = u.id";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Doctor d = new Doctor();
            d.setId(rs.getInt("id"));
            d.setUserId(rs.getInt("user_id"));
            d.setDepartmentId(rs.getInt("department_id"));
            d.setSpecialization(rs.getString("specialization"));
            d.setExperience(rs.getInt("experience"));
            d.setConsultationFee(rs.getBigDecimal("consultation_fee"));
            d.setAvailabilityStatus(rs.getString("availability_status"));
            d.setDoctorName(rs.getString("doctorName"));
            return d;
        });
    }

    public Optional<Doctor> getDoctorById(Integer id) {
        return doctorRepository.findById(id);
    }

    public Optional<Doctor> getDoctorByUserId(Integer userId) {
        return doctorRepository.findByUserId(userId);
    }

    public Doctor saveDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }
}
