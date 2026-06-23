package com.hospital.hms.repository;

import com.hospital.hms.model.User;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User, Integer> {
    
    @Query("SELECT * FROM users WHERE username = :username")
    Optional<User> findByUsername(String username);
    
    @Query("SELECT * FROM users WHERE email = :email")
    Optional<User> findByEmail(String email);
    
    @Query("SELECT COUNT(*) FROM users WHERE role = :role")
    long countByRole(User.Role role);

    @Query("SELECT u.* FROM users u JOIN patients p ON p.user_id = u.id WHERE p.id = :patientId")
    Optional<User> findByPatientId(Integer patientId);

    @Query("SELECT u.* FROM users u JOIN doctors d ON d.user_id = u.id WHERE d.id = :doctorId")
    Optional<User> findByDoctorId(Integer doctorId);
}
