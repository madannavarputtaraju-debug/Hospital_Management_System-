package com.hospital.hms.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("doctors")
public class Doctor {
    @Id
    private Integer id;
    private Integer userId;
    private Integer departmentId;
    private String specialization;
    private Integer experience;
    private BigDecimal consultationFee;
    private String availabilityStatus;

    @Transient
    private String doctorName;
}
