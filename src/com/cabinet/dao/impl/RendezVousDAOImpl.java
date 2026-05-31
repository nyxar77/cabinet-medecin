package com.cabinet.dao.impl;

import com.cabinet.config.TextStorageEngine;
import com.cabinet.dao.interfaces.RendezVousDAO;
import com.cabinet.model.RendezVous;
import com.cabinet.model.enums.StatutRendezVous;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RendezVousDAOImpl implements RendezVousDAO {

    @Override
    public List<RendezVous> findAll() {
        List<RendezVous> liste = new ArrayList<>();
        List<String> lignes = TextStorageEngine.lireToutesLesLignes();

        boolean dansTableRDV = false;
        RendezVous currentRDV = null;

        for (String ligne : lignes) {
            String ligneNettoyee = ligne.replace("\r", "").trim();

            if (ligneNettoyee.isEmpty() || ligneNettoyee.startsWith("==") || ligneNettoyee.startsWith("--")) {
                continue;
            }

            if (ligneNettoyee.contains("TABLE: RENDEZ_VOUS")) {
                dansTableRDV = true;
                continue;
            } else if (ligneNettoyee.contains("TABLE:")) {
                if (dansTableRDV && currentRDV != null) {
                    liste.add(currentRDV);
                    currentRDV = null;
                }
                dansTableRDV = false;
                continue;
            }

            if (dansTableRDV) {
                String[] parties = ligneNettoyee.split(":", 2);
                if (parties.length < 2) continue;

                String cle = parties[0].trim();
                String valeur = parties[1].trim();

                if (cle.equals("id_rdv")) {
                    if (currentRDV != null) {
                        liste.add(currentRDV);
                    }
                    currentRDV = new RendezVous();
                    currentRDV.setIdRendezVous(Long.parseLong(valeur));
                } else if (currentRDV != null) {
                    switch (cle) {
                        case "id_patient" -> currentRDV.setIdPatient(Long.parseLong(valeur));
                        case "id_medecin" -> currentRDV.setIdMedecin(Long.parseLong(valeur));
                        case "date_rdv" -> currentRDV.setDateRendezVous(LocalDate.parse(valeur));
                        case "heure_rdv" -> currentRDV.setHeureRendezVous(LocalTime.parse(valeur));
                        case "motif" -> currentRDV.setMotif(valeur);
                        case "statut" -> currentRDV.setStatut(StatutRendezVous.valueOf(valeur.toUpperCase()));
                    }
                }
            }
        }

        if (dansTableRDV && currentRDV != null) {
            liste.add(currentRDV);
        }
        return liste;
    }

    @Override
    public Optional<RendezVous> findById(Long id) {
        return findAll().stream().filter(r -> r.getIdRendezVous().equals(id)).findFirst();
    }

    @Override
    public List<RendezVous> findByPatientId(Long idPatient) {
        return findAll().stream().filter(r -> r.getIdPatient().equals(idPatient)).toList();
    }

    @Override
    public boolean save(RendezVous rdv) {
        List<RendezVous> tousLesRDV = findAll();
        long nouvelId = tousLesRDV.isEmpty() ? 1L : tousLesRDV.get(tousLesRDV.size() - 1).getIdRendezVous() + 1;
        rdv.setIdRendezVous(nouvelId);
        tousLesRDV.add(rdv);
        return synchroniserFichier(tousLesRDV);
    }

    @Override
    public boolean update(RendezVous rdv) {
        List<RendezVous> tousLesRDV = findAll();
        boolean trouve = false;
        for (int i = 0; i < tousLesRDV.size(); i++) {
            if (tousLesRDV.get(i).getIdRendezVous().equals(rdv.getIdRendezVous())) {
                tousLesRDV.set(i, rdv);
                trouve = true;
                break;
            }
        }
        return trouve && synchroniserFichier(tousLesRDV);
    }

    @Override
    public boolean delete(Long id) {
        List<RendezVous> tousLesRDV = findAll();
        boolean supprime = tousLesRDV.removeIf(r -> r.getIdRendezVous().equals(id));
        return supprime && synchroniserFichier(tousLesRDV);
    }

    private boolean synchroniserFichier(List<RendezVous> listeRDV) {
        List<String> nouveauContenu = new ArrayList<>();
        List<String> lignesExistantes = TextStorageEngine.lireToutesLesLignes();
        List<String> contenuApresRendezVous = new ArrayList<>();


        boolean tableRendezVousTrouvee = false;
        boolean dansTableRendezVous = false;
        for (String ligne : lignesExistantes) {
            String ln = ligne.replace("\r", "").trim();
            if (ln.contains("TABLE: RENDEZ_VOUS")) {
                tableRendezVousTrouvee = true;
                dansTableRendezVous = true;
                continue;
            }
            if (dansTableRendezVous && ln.contains("TABLE:")) {
                dansTableRendezVous = false;
            }
            if (!tableRendezVousTrouvee) {
                nouveauContenu.add(ligne);
            } else if (!dansTableRendezVous) {
                contenuApresRendezVous.add(ligne);
            }
        }


        while (!nouveauContenu.isEmpty() && nouveauContenu.get(nouveauContenu.size() - 1).trim().isEmpty()) {
            nouveauContenu.remove(nouveauContenu.size() - 1);
        }
        nouveauContenu.add("");


        nouveauContenu.add("================================================================================");
        nouveauContenu.add("TABLE: RENDEZ_VOUS");
        nouveauContenu.add("================================================================================");

        for (RendezVous r : listeRDV) {
            nouveauContenu.add("id_rdv: " + r.getIdRendezVous());
            nouveauContenu.add("id_patient: " + r.getIdPatient());
            nouveauContenu.add("id_medecin: " + r.getIdMedecin());
            nouveauContenu.add("date_rdv: " + r.getDateRendezVous().toString());
            nouveauContenu.add("heure_rdv: " + r.getHeureRendezVous().toString());
            nouveauContenu.add("motif: " + r.getMotif());
            nouveauContenu.add("statut: " + r.getStatut().name());
            nouveauContenu.add("--------------------------------------------------------------------------------");
        }

        while (!contenuApresRendezVous.isEmpty() && contenuApresRendezVous.get(0).trim().isEmpty()) {
            contenuApresRendezVous.remove(0);
        }
        if (!contenuApresRendezVous.isEmpty()) {
            nouveauContenu.add("");
            nouveauContenu.addAll(contenuApresRendezVous);
        }

        TextStorageEngine.ecrireLignes(nouveauContenu);
        return true;
    }
}
