package com.cabinet.dao.interfaces;

import com.cabinet.model.Patient;
import java.util.List;
import java.util.Optional;

public interface PatientDAO {
    List<Patient> findAll();
    Optional<Patient> findById(Long id);
    boolean save(Patient patient);
    boolean update(Patient patient);
    boolean delete(Long id);
}