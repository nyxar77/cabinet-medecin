package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class Ordonnance extends BaseEntity {
    private Long idOrd;
    private LocalDate date;
    private Consultation consultation;
}