package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.cabinet.model.enums.FormeMedicament;

@Data
@EqualsAndHashCode(callSuper = true)
public class Medicament extends BaseEntity {
    private Long idMct;
    private String nom;
    private String laboratoire;
    private String type;
    private FormeMedicament forme;
    private boolean remboursable;
    private Double prixUnitaire;
    private String description;
}