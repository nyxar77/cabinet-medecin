package com.cabinet.dao.interfaces;

import com.cabinet.model.RendezVous;
import java.util.List;
import java.util.Optional;

public interface RendezVousDAO {
    List<RendezVous> findAll();
    Optional<RendezVous> findById(Long id);
    List<RendezVous> findByPatientId(Long idPatient);
    boolean save(RendezVous rdv);
    boolean update(RendezVous rdv);
    boolean delete(Long id);
}