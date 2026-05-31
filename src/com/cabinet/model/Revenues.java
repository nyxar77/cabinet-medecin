package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class Revenues extends BaseEntity {
    private String titre;
    private String description;
    private Double montant;
    private LocalDateTime date;
}