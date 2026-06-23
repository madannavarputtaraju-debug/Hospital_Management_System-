package com.hospital.hms.repository;

import com.hospital.hms.model.Patient;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends CrudRepository<Patient, Integer> {
    Optional<Patient> findByUserId(Integer userId);

    @Query("SELECT p.*, u.full_name as fullName, u.email as email FROM patients p JOIN users u ON p.user_id = u.id")
    List<Patient> findAllWithNames();
}
