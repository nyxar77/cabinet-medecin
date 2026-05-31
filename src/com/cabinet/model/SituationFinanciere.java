package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.cabinet.model.enums.StatutSituation;
import com.cabinet.model.enums.TypePromo;

@Data
@EqualsAndHashCode(callSuper = true)
public class SituationFinanciere extends BaseEntity {
    private Long idSF;
    private Double totaleDesActes;
    private Double totalePaye;
    private Double credit;
    private StatutSituation statut;
    private TypePromo enPromo;
    private DossierMedical dossierMedical;
}