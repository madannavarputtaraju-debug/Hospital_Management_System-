package com.hospital.hms.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("receptionists")
public class Receptionist {
    @Id
    private Integer id;
    private Integer userId;
    private String shiftTime;

    @Transient
    private String fullName;
    
    @Transient
    private String email;
}
