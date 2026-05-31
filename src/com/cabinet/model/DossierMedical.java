package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class DossierMedical extends BaseEntity {
    private Long idDM;
    private LocalDate dateDeCreation;
    private Patient patient;
}