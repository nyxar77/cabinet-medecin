package com.cabinet.dao.interfaces;

import com.cabinet.model.Consultation;
import java.util.List;
import java.util.Optional;

public interface ConsultationDAO {
    List<Consultation> findAll();
    Optional<Consultation> findById(Long id);
    Optional<Consultation> findByRendezVousId(Long idRendezVous);
    boolean save(Consultation consultation);
}