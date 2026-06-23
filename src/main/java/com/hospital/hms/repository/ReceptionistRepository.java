package com.hospital.hms.repository;

import com.hospital.hms.model.Receptionist;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReceptionistRepository extends CrudRepository<Receptionist, Integer> {
    @Query("SELECT r.id, r.user_id as userId, r.shift_time as shiftTime, u.full_name as fullName, u.email as email FROM receptionists r JOIN users u ON r.user_id = u.id WHERE r.user_id = :userId")
    Optional<Receptionist> findByUserId(Integer userId);

    @Query("SELECT r.id, r.user_id as userId, r.shift_time as shiftTime, u.full_name as fullName, u.email as email FROM receptionists r JOIN users u ON r.user_id = u.id")
    List<Receptionist> findAllWithNames();
}
