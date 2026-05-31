package com.cabinet.model;

import com.cabinet.model.enums.StatutRendezVous;
import java.time.LocalDate;
import java.time.LocalTime;

public class RendezVous {
    private Long idRendezVous;
    private Long idPatient;
    private Long idMedecin;
    private LocalDate dateRendezVous;
    private LocalTime heureRendezVous;
    private String motif;
    private StatutRendezVous statut;


    public RendezVous() {}


    public Long getIdRendezVous() { return idRendezVous; }
    public void setIdRendezVous(Long idRendezVous) { this.idRendezVous = idRendezVous; }

    public Long getIdPatient() { return idPatient; }
    public void setIdPatient(Long idPatient) { this.idPatient = idPatient; }

    public Long getIdMedecin() { return idMedecin; }
    public void setIdMedecin(Long idMedecin) { this.idMedecin = idMedecin; }

    public LocalDate getDateRendezVous() { return dateRendezVous; }
    public void setDateRendezVous(LocalDate dateRendezVous) { this.dateRendezVous = dateRendezVous; }

    public LocalTime getHeureRendezVous() { return heureRendezVous; }
    public void setHeureRendezVous(LocalTime heureRendezVous) { this.heureRendezVous = heureRendezVous; }

    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    public StatutRendezVous getStatut() { return statut; }
    public void setStatut(StatutRendezVous statut) { this.statut = statut; }
}