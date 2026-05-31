package com.cabinet.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.cabinet.model.enums.Sexe;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class Utilisateur extends BaseEntity {
    private String nom;
    private String email;
    private String cin;
    private String tel;
    private Sexe sexe;
    private String login;
    private String motDePass;
    private LocalDate lastLoginDate;
    private LocalDate dateNaissance;
    private Role role;
}