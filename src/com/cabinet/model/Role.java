package com.cabinet.model;

import lombok.Data;
import com.cabinet.model.enums.LibelleRole;
import java.util.List;

@Data
public class Role {
    private Long idRole;
    private LibelleRole libelle;
    private List<String> privileges;
}
