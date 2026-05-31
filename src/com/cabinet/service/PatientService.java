package com.cabinet.service;

import com.cabinet.dao.impl.PatientDAOImpl;
import com.cabinet.dao.interfaces.PatientDAO;
import com.cabinet.model.Patient;

import java.util.List;
import java.util.Optional;

public class PatientService {

    private final PatientDAO patientDAO;

    public PatientService() {
        this.patientDAO = new PatientDAOImpl();
    }

    public List<Patient> récupérerTousLesPatients() {
        return patientDAO.findAll();
    }

    public Optional<Patient> trouverPatientParId(Long id) {
        return patientDAO.findById(id);
    }

    public boolean enregistrerPatient(Patient patient) {

        if (patient.getNom() == null || patient.getNom().isBlank()) {
            System.out.println("Erreur validation : Le nom du patient est obligatoire.");
            return false;
        }
        if (patient.getTelephone() == null || patient.getTelephone().isBlank()) {
            System.out.println("Erreur validation : Le téléphone du patient est obligatoire.");
            return false;
        }
        return patientDAO.save(patient);
    }

    public boolean modifierPatient(Patient patient) {
        return patientDAO.update(patient);
    }

    public boolean supprimerPatient(Long id) {
        return patientDAO.delete(id);
    }
}
