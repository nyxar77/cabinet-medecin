package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.cabinet.model.enums.Sexe;
import com.cabinet.model.enums.Assurance;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class Patient extends BaseEntity {
    private Long idPatient;
    private String nom;
    private LocalDate dateDeNaissance;
    private Sexe sexe;
    private String adresse;
    private String telephone;
    private Assurance assurance;
}