package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Medecin extends Staff {
    private String specialite;
}
