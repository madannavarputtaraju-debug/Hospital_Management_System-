package com.hospital.hms.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("patients")
public class Patient {
    @Id
    private Integer id;
    private Integer userId;
    private LocalDate dob;
    private String gender;
    private String bloodGroup;
    private String address;
    private String medicalHistory;
    
    @Transient
    private String fullName;
    
    @Transient
    private String email;
}
