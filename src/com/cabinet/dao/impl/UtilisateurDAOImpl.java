package com.cabinet.dao.impl;

import com.cabinet.config.TextStorageEngine;
import com.cabinet.dao.interfaces.UtilisateurDAO;
import com.cabinet.model.Utilisateur;
import com.cabinet.model.enums.Sexe;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilisateurDAOImpl implements UtilisateurDAO {

    @Override
    public List<Utilisateur> findAll() {
        List<Utilisateur> liste = new ArrayList<>();
        List<String> lignes = TextStorageEngine.lireToutesLesLignes();

        boolean dansTableUser = false;
        Utilisateur currentUser = null;

        for (String ligne : lignes) {
            String ligneNettoyee = ligne.replace("\r", "").trim();

            if (ligneNettoyee.isEmpty() || ligneNettoyee.startsWith("==") || ligneNettoyee.startsWith("--")) {
                continue;
            }

            if (ligneNettoyee.contains("TABLE: UTILISATEURS")) {
                dansTableUser = true;
                continue;
            } else if (ligneNettoyee.contains("TABLE:")) {
                if (dansTableUser && currentUser != null) {
                    liste.add(currentUser);
                    currentUser = null;
                }
                dansTableUser = false;
                continue;
            }

            if (dansTableUser) {
                String[] parties = ligneNettoyee.split(":", 2);
                if (parties.length < 2) continue;

                String cle = parties[0].replace("\r", "").trim();
                String valeur = parties[1].replace("\r", "").trim();

                if (cle.equals("id_user")) {
                    if (currentUser != null) {
                        liste.add(currentUser);
                    }
                    currentUser = new Utilisateur();
                    currentUser.setIdIdentite(Long.parseLong(valeur));
                } else if (currentUser != null) {
                    switch (cle) {
                        case "nom" -> currentUser.setNom(valeur);
                        case "email" -> currentUser.setEmail(valeur);
                        case "cin" -> currentUser.setCin(valeur);
                        case "tel" -> currentUser.setTel(valeur);
                        case "sexe" -> currentUser.setSexe(Sexe.valueOf(valeur.toUpperCase()));
                        case "login" -> currentUser.setLogin(valeur);
                        case "mot_de_pass" -> currentUser.setMotDePass(valeur);
                        case "date_creation" -> currentUser.setDateCreation(LocalDate.parse(valeur));
                        case "cree_par" -> currentUser.setCreePar(valeur);
                    }
                }
            }
        }

        if (dansTableUser && currentUser != null) {
            liste.add(currentUser);
        }
        return liste;
    }

    @Override
    public Optional<Utilisateur> findByLogin(String login) {
        if (login == null) return Optional.empty();
        String loginNettoye = login.replace("\r", "").trim();
        return findAll().stream()
                .filter(u -> u.getLogin() != null && u.getLogin().equalsIgnoreCase(loginNettoye))
                .findFirst();
    }

    @Override
    public boolean create(Utilisateur user) {
        List<Utilisateur> tousLesUsers = findAll();

        long nouvelId = tousLesUsers.isEmpty() ? 1L : tousLesUsers.get(tousLesUsers.size() - 1).getIdIdentite() + 1;
        user.setIdIdentite(nouvelId);

        tousLesUsers.add(user);
        sauvegarderTableUser(tousLesUsers);
        return true;
    }

    private void sauvegarderTableUser(List<Utilisateur> liste) {
        List<String> nouveauContenu = new ArrayList<>();

        nouveauContenu.add("================================================================================");
        nouveauContenu.add("TABLE: UTILISATEURS");
        nouveauContenu.add("================================================================================");

        for (Utilisateur u : liste) {
            nouveauContenu.add("id_user: " + u.getIdIdentite());
            nouveauContenu.add("nom: " + u.getNom());
            nouveauContenu.add("email: " + u.getEmail());
            nouveauContenu.add("cin: " + u.getCin());
            nouveauContenu.add("tel: " + u.getTel());
            nouveauContenu.add("sexe: " + u.getSexe().name());
            nouveauContenu.add("login: " + u.getLogin());
            nouveauContenu.add("mot_de_pass: " + u.getMotDePass());
            nouveauContenu.add("date_creation: " + u.getDateCreation().toString());
            nouveauContenu.add("cree_par: " + u.getCreePar());
            nouveauContenu.add("--------------------------------------------------------------------------------");
        }

        TextStorageEngine.ecrireLignes(nouveauContenu);
    }

    @Override public Optional<Utilisateur> findById(Long id) { return findAll().stream().filter(u -> u.getIdIdentite().equals(id)).findFirst(); }
    @Override public boolean update(Utilisateur user) { return false; }
    @Override public boolean delete(Long id) { return false; }
}
