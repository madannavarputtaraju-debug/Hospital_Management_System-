package com.hospital.hms.service;

import com.hospital.hms.model.Patient;
import com.hospital.hms.model.User;
import com.hospital.hms.repository.PatientRepository;
import com.hospital.hms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerUser(User user) {
        log.info("Registering user: {}", user.getUsername());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        User savedUser = userRepository.save(user);
        
        log.info("User saved with ID: {}", savedUser.getId());
        
        // Auto-create patient record if role is PATIENT
        if (user.getRole() == User.Role.PATIENT) {
            Patient patient = new Patient();
            patient.setUserId(savedUser.getId());
            patientRepository.save(patient);
            log.info("Patient record created for user ID: {}", savedUser.getId());
        }
        
        return savedUser;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public long countByRole(User.Role role) {
        return userRepository.countByRole(role);
    }
}
