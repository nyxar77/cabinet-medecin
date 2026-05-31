package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.cabinet.model.enums.Mois;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class AgendaMensuel extends BaseEntity {
    private Mois mois;
    private List<String> joursNonDisponible;
    private Medecin medecin;
}