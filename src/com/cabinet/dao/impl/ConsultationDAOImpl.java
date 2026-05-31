package com.cabinet.dao.impl;

import com.cabinet.config.TextStorageEngine;
import com.cabinet.dao.interfaces.ConsultationDAO;
import com.cabinet.model.Consultation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConsultationDAOImpl implements ConsultationDAO {

    @Override
    public List<Consultation> findAll() {
        List<Consultation> liste = new ArrayList<>();
        List<String> lignes = TextStorageEngine.lireToutesLesLignes();

        boolean dansTableConsultation = false;
        Consultation currentCons = null;

        for (String ligne : lignes) {
            String ligneNettoyee = ligne.replace("\r", "").trim();

            if (ligneNettoyee.isEmpty() || ligneNettoyee.startsWith("==") || ligneNettoyee.startsWith("--")) {
                continue;
            }

            if (ligneNettoyee.contains("TABLE: CONSULTATIONS")) {
                dansTableConsultation = true;
                continue;
            } else if (ligneNettoyee.contains("TABLE:")) {
                if (dansTableConsultation && currentCons != null) {
                    liste.add(currentCons);
                    currentCons = null;
                }
                dansTableConsultation = false;
                continue;
            }

            if (dansTableConsultation) {
                String[] parties = ligneNettoyee.split(":", 2);
                if (parties.length < 2) continue;

                String cle = parties[0].trim();
                String valeur = parties[1].trim();

                if (cle.equals("id_consultation")) {
                    if (currentCons != null) {
                        liste.add(currentCons);
                    }
                    currentCons = new Consultation();
                    currentCons.setIdConsultation(Long.parseLong(valeur));
                } else if (currentCons != null) {
                    switch (cle) {
                        case "id_rdv" -> currentCons.setIdRendezVous(Long.parseLong(valeur));
                        case "date_consultation" -> currentCons.setDateConsultation(LocalDate.parse(valeur));
                        case "observations" -> currentCons.setObservations(valeur);
                        case "diagnostic" -> currentCons.setDiagnostic(valeur);
                        case "ordonnance" -> currentCons.setOrdonnance(valeur);
                    }
                }
            }
        }

        if (dansTableConsultation && currentCons != null) {
            liste.add(currentCons);
        }
        return liste;
    }

    @Override
    public Optional<Consultation> findById(Long id) {
        return findAll().stream().filter(c -> c.getIdConsultation().equals(id)).findFirst();
    }

    @Override
    public Optional<Consultation> findByRendezVousId(Long idRendezVous) {
        return findAll().stream().filter(c -> c.getIdRendezVous().equals(idRendezVous)).findFirst();
    }

    @Override
    public boolean save(Consultation consultation) {
        List<Consultation> toutesLesConsultations = findAll();
        long nouvelId = toutesLesConsultations.isEmpty() ? 1L : toutesLesConsultations.get(toutesLesConsultations.size() - 1).getIdConsultation() + 1;
        consultation.setIdConsultation(nouvelId);
        toutesLesConsultations.add(consultation);
        return synchroniserFichier(toutesLesConsultations);
    }

    private boolean synchroniserFichier(List<Consultation> listeConsultations) {
        List<String> nouveauContenu = new ArrayList<>();
        List<String> lignesExistantes = TextStorageEngine.lireToutesLesLignes();


        for (String ligne : lignesExistantes) {
            String ln = ligne.replace("\r", "").trim();
            if (ln.contains("TABLE: CONSULTATIONS")) {
                break;
            }
            nouveauContenu.add(ligne);
        }

        while (!nouveauContenu.isEmpty() && nouveauContenu.get(nouveauContenu.size() - 1).trim().isEmpty()) {
            nouveauContenu.remove(nouveauContenu.size() - 1);
        }
        nouveauContenu.add("");


        nouveauContenu.add("================================================================================");
        nouveauContenu.add("TABLE: CONSULTATIONS");
        nouveauContenu.add("================================================================================");

        for (Consultation c : listeConsultations) {
            nouveauContenu.add("id_consultation: " + c.getIdConsultation());
            nouveauContenu.add("id_rdv: " + c.getIdRendezVous());
            nouveauContenu.add("date_consultation: " + c.getDateConsultation().toString());
            nouveauContenu.add("observations: " + c.getObservations());
            nouveauContenu.add("diagnostic: " + c.getDiagnostic());
            nouveauContenu.add("ordonnance: " + c.getOrdonnance());
            nouveauContenu.add("--------------------------------------------------------------------------------");
        }

        TextStorageEngine.ecrireLignes(nouveauContenu);
        return true;
    }
}