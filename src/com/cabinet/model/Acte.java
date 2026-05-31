package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Acte extends BaseEntity {
    private Long idActe;
    private String libelle;
    private String categorie;
    private Double prixDeBase;
}