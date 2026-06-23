package com.hospital.hms.repository;

import com.hospital.hms.model.Prescription;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface PrescriptionRepository extends CrudRepository<Prescription, Integer> {
    List<Prescription> findByPatientId(Integer patientId);
    
    @Query("SELECT * FROM prescriptions WHERE appointment_id = :appointmentId")
    Prescription findByAppointmentId(Integer appointmentId);
}
