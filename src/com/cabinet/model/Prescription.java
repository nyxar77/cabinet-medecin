package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Prescription extends BaseEntity {
    private Long idPr;
    private int quantite;
    private String frequence;
    private int dureeEnJours;
    private Ordonnance ordonnance;
    private Medicament medicament;
}