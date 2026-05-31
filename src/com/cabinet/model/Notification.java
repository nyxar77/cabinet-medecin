package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.cabinet.model.enums.PrioriteNotif;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class Notification extends BaseEntity {
    private Long id;
    private String titre;
    private String message;
    private LocalDate date;
    private LocalTime time;
    private String type;
    private PrioriteNotif priorite;
    private boolean lue;
}