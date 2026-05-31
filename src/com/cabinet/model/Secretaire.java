package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Secretaire extends Staff {
    private String numCNSS;
    private Double commission;
}