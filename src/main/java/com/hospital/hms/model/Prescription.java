package com.hospital.hms.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("prescriptions")
public class Prescription {
    @Id
    private Integer id;
    private Integer appointmentId;
    private Integer doctorId;
    private Integer patientId;
    private String diagnosis;
    private String medicines;
    private String instructions;
    private LocalDateTime date;
}
