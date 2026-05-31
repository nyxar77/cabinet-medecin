package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class InterventionMedecin extends BaseEntity {
    private Long idIM;
    private Double prixDePatient;
    private Integer numDent;
    private Consultation consultation;
    private Acte acte;
}