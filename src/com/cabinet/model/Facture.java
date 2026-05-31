package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.cabinet.model.enums.StatutFacture;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class Facture extends BaseEntity {
    private Long idFacture;
    private Double totaleFacture;
    private Double totalePaye;
    private Double reste;
    private StatutFacture statut;
    private LocalDateTime dateFacture;
    private Consultation consultation;
}