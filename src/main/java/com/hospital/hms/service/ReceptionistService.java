package com.hospital.hms.service;

import com.hospital.hms.model.Receptionist;
import com.hospital.hms.repository.ReceptionistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReceptionistService {
    private final ReceptionistRepository receptionistRepository;
    private final JdbcTemplate jdbcTemplate;

    public List<Receptionist> getAllReceptionists() {
        String sql = "SELECT r.*, u.full_name as fullName, u.email as email FROM receptionists r JOIN users u ON r.user_id = u.id";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Receptionist r = new Receptionist();
            r.setId(rs.getInt("id"));
            r.setUserId(rs.getInt("user_id"));
            r.setShiftTime(rs.getString("shift_time"));
            r.setFullName(rs.getString("fullName"));
            r.setEmail(rs.getString("email"));
            return r;
        });
    }

    public Optional<Receptionist> getReceptionistById(Integer id) {
        return receptionistRepository.findById(id);
    }

    public Receptionist saveReceptionist(Receptionist receptionist) {
        return receptionistRepository.save(receptionist);
    }

    public void deleteReceptionist(Integer id) {
        receptionistRepository.deleteById(id);
    }
}
