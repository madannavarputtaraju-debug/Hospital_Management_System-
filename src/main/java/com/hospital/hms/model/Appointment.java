package com.hospital.hms.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("appointments")
public class Appointment {
    @Id
    private Integer id;
    private Integer patientId;
    private Integer doctorId;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private Status status;
    private String reason;
    private LocalDateTime createdAt;

    @Transient
    private String patientName;
    
    @Transient
    private String doctorName;

    public enum Status {
        PENDING, APPROVED, CANCELLED, COMPLETED
    }
}
