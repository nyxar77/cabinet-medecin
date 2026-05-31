package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.cabinet.model.enums.NiveauRisque;

@Data
@EqualsAndHashCode(callSuper = true)
public class Antecedent extends BaseEntity {
    private Long idAntecedent;
    private String nom;
    private String categorie;
    private NiveauRisque niveauDeRisque;
}