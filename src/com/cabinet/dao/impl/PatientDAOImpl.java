package com.cabinet.dao.impl;

import com.cabinet.config.TextStorageEngine;
import com.cabinet.dao.interfaces.PatientDAO;
import com.cabinet.model.Patient;
import com.cabinet.model.enums.Assurance;
import com.cabinet.model.enums.Sexe;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PatientDAOImpl implements PatientDAO {

    @Override
    public List<Patient> findAll() {
        List<Patient> liste = new ArrayList<>();
        List<String> lignes = TextStorageEngine.lireToutesLesLignes();

        boolean dansTablePatient = false;
        Patient currentPatient = null;

        for (String ligne : lignes) {
            String ligneNettoyee = ligne.replace("\r", "").trim();

            if (ligneNettoyee.isEmpty() || ligneNettoyee.startsWith("==") || ligneNettoyee.startsWith("--")) {
                continue;
            }


            if (ligneNettoyee.contains("TABLE: PATIENTS")) {
                dansTablePatient = true;
                continue;
            } else if (ligneNettoyee.contains("TABLE:")) {
                if (dansTablePatient && currentPatient != null) {
                    liste.add(currentPatient);
                    currentPatient = null;
                }
                dansTablePatient = false;
                continue;
            }

            if (dansTablePatient) {
                String[] parties = ligneNettoyee.split(":", 2);
                if (parties.length < 2) continue;

                String cle = parties[0].trim();
                String valeur = parties[1].trim();

                if (cle.equals("id_patient")) {
                    if (currentPatient != null) {
                        liste.add(currentPatient);
                    }
                    currentPatient = new Patient();
                    currentPatient.setIdPatient(Long.parseLong(valeur));
                } else if (currentPatient != null) {
                    switch (cle) {
                        case "nom" -> currentPatient.setNom(valeur);
                        case "date_naissance" -> currentPatient.setDateDeNaissance(LocalDate.parse(valeur));
                        case "sexe" -> currentPatient.setSexe(Sexe.valueOf(valeur.toUpperCase()));
                        case "adresse" -> currentPatient.setAdresse(valeur);
                        case "telephone" -> currentPatient.setTelephone(valeur);
                        case "assurance" -> currentPatient.setAssurance(Assurance.valueOf(valeur.toUpperCase()));
                        case "cree_par" -> currentPatient.setCreePar(valeur);
                        case "date_creation" -> currentPatient.setDateCreation(LocalDate.parse(valeur));
                    }
                }
            }
        }

        if (dansTablePatient && currentPatient != null) {
            liste.add(currentPatient);
        }
        return liste;
    }

    @Override
    public Optional<Patient> findById(Long id) {
        if (id == null) return Optional.empty();
        return findAll().stream().filter(p -> id.equals(p.getIdPatient())).findFirst();
    }

    @Override
    public boolean save(Patient patient) {
        List<Patient> tousLesPatients = findAll();


        long nouvelId = tousLesPatients.isEmpty() ? 1L : tousLesPatients.get(tousLesPatients.size() - 1).getIdPatient() + 1;
        patient.setIdPatient(nouvelId);

        tousLesPatients.add(patient);


        return synchroniserFichier(tousLesPatients);
    }

    @Override
    public boolean update(Patient patient) {
        List<Patient> tousLesPatients = findAll();
        boolean trouve = false;

        for (int i = 0; i < tousLesPatients.size(); i++) {
            if (tousLesPatients.get(i).getIdPatient().equals(patient.getIdPatient())) {
                tousLesPatients.set(i, patient);
                trouve = true;
                break;
            }
        }

        if (trouve) {
            return synchroniserFichier(tousLesPatients);
        }
        return false;
    }

    @Override
    public boolean delete(Long id) {
        List<Patient> tousLesPatients = findAll();
        boolean supprime = tousLesPatients.removeIf(p -> p.getIdPatient().equals(id));

        if (supprime) {
            return synchroniserFichier(tousLesPatients);
        }
        return false;
    }

    /**
     * Reconstruit proprement le fichier en préservant la table Utilisateurs et en écrivant la table Patients
     */
    private boolean synchroniserFichier(List<Patient> listePatients) {
        List<String> nouveauContenu = new ArrayList<>();
        List<String> lignesExistantes = TextStorageEngine.lireToutesLesLignes();


        boolean dansTableUser = false;
        nouveauContenu.add("================================================================================");
        nouveauContenu.add("TABLE: UTILISATEURS");
        nouveauContenu.add("================================================================================");

        for (String ligne : lignesExistantes) {
            String ln = ligne.replace("\r", "").trim();
            if (ln.contains("TABLE: UTILISATEURS")) {
                dansTableUser = true;
                continue;
            }
            if (ln.contains("TABLE: PATIENTS")) {
                dansTableUser = false;
                break;
            }
            if (dansTableUser && !ln.startsWith("==")) {
                nouveauContenu.add(ligne);
            }
        }


        if (!nouveauContenu.get(nouveauContenu.size() - 1).startsWith("---")) {
            nouveauContenu.add("--------------------------------------------------------------------------------");
        }
        nouveauContenu.add("");


        nouveauContenu.add("================================================================================");
        nouveauContenu.add("TABLE: PATIENTS");
        nouveauContenu.add("================================================================================");

        for (Patient p : listePatients) {
            nouveauContenu.add("id_patient: " + p.getIdPatient());
            nouveauContenu.add("nom: " + p.getNom());
            nouveauContenu.add("date_naissance: " + (p.getDateDeNaissance() != null ? p.getDateDeNaissance().toString() : ""));
            nouveauContenu.add("sexe: " + (p.getSexe() != null ? p.getSexe().name() : "MASCULIN"));
            nouveauContenu.add("adresse: " + (p.getAdresse() != null ? p.getAdresse() : ""));
            nouveauContenu.add("telephone: " + (p.getTelephone() != null ? p.getTelephone() : ""));
            nouveauContenu.add("assurance: " + (p.getAssurance() != null ? p.getAssurance().name() : "SANS"));


            String auteur = (p.getCreePar() != null) ? p.getCreePar() : "SYSTEM";
            String dateCrea = (p.getDateCreation() != null) ? p.getDateCreation().toString() : LocalDate.now().toString();

            nouveauContenu.add("cree_par: " + auteur);
            nouveauContenu.add("date_creation: " + dateCrea);
            nouveauContenu.add("--------------------------------------------------------------------------------");
        }

        TextStorageEngine.ecrireLignes(nouveauContenu);
        return true;
    }
}