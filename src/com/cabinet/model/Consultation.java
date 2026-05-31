package com.cabinet.model;

import java.time.LocalDate;

public class Consultation {
    private Long idConsultation;
    private Long idRendezVous;
    private LocalDate dateConsultation;
    private String observations;
    private String diagnostic;
    private String ordonnance;


    public Consultation() {}


    public Long getIdConsultation() { return idConsultation; }
    public void setIdConsultation(Long idConsultation) { this.idConsultation = idConsultation; }

    public Long getIdRendezVous() { return idRendezVous; }
    public void setIdRendezVous(Long idRendezVous) { this.idRendezVous = idRendezVous; }

    public LocalDate getDateConsultation() { return dateConsultation; }
    public void setDateConsultation(LocalDate dateConsultation) { this.dateConsultation = dateConsultation; }

    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }

    public String getDiagnostic() { return diagnostic; }
    public void setDiagnostic(String diagnostic) { this.diagnostic = diagnostic; }

    public String getOrdonnance() { return ordonnance; }
    public void setOrdonnance(String ordonnance) { this.ordonnance = ordonnance; }
}