package com.hospital.hms.repository;

import com.hospital.hms.model.Doctor;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface DoctorRepository extends CrudRepository<Doctor, Integer> {
    @Query("SELECT d.*, u.full_name as doctorName FROM doctors d JOIN users u ON d.user_id = u.id WHERE d.user_id = :userId")
    Optional<Doctor> findByUserId(Integer userId);
    List<Doctor> findByDepartmentId(Integer departmentId);
    
    @Query("SELECT d.*, u.full_name as doctorName FROM doctors d JOIN users u ON d.user_id = u.id")
    List<Doctor> findAllWithNames();
}
