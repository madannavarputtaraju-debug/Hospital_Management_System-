package com.hospital.hms.repository;

import com.hospital.hms.model.Appointment;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AppointmentRepository extends CrudRepository<Appointment, Integer> {
    List<Appointment> findByPatientId(Integer patientId);
    List<Appointment> findByDoctorId(Integer doctorId);
    
    @Query("SELECT a.*, u.full_name as patientName, d_u.full_name as doctorName FROM appointments a " +
           "JOIN patients p ON a.patient_id = p.id JOIN users u ON p.user_id = u.id " +
           "JOIN doctors d ON a.doctor_id = d.id JOIN users d_u ON d.user_id = d_u.id")
    List<Appointment> findAllWithNames();

    @Query("SELECT a.*, u.full_name as patientName, d_u.full_name as doctorName FROM appointments a " +
           "JOIN patients p ON a.patient_id = p.id JOIN users u ON p.user_id = u.id " +
           "JOIN doctors d ON a.doctor_id = d.id JOIN users d_u ON d.user_id = d_u.id " +
           "WHERE a.patient_id = :patientId")
    List<Appointment> findByPatientIdWithNames(Integer patientId);
}
