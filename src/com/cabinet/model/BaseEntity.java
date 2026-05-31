package com.cabinet.model;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public abstract class BaseEntity {
    private Long idIdentite;
    private LocalDate dateCreation;
    private LocalDateTime dateDerniereModification;
    private String modifiePar;
    private String creePar;
}
