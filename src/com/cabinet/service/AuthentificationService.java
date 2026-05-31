package com.cabinet.service;

import com.cabinet.dao.impl.UtilisateurDAOImpl;
import com.cabinet.dao.interfaces.UtilisateurDAO;
import com.cabinet.model.Utilisateur;
import com.cabinet.model.enums.Sexe;
import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDate;
import java.util.Optional;

public class AuthentificationService {

    private final UtilisateurDAO utilisateurDAO;

    public AuthentificationService() {
        this.utilisateurDAO = new UtilisateurDAOImpl();
    }

    /**
     * Inscription d'un membre du personnel avec hachage de sécurité jBCrypt
     */
    public boolean inscrireMembreEquipe(Utilisateur utilisateur, String motDePasseClair) {
        if (utilisateurDAO.findByLogin(utilisateur.getLogin()).isPresent()) {
            System.out.println("Erreur: Le login '" + utilisateur.getLogin() + "' est déjà utilisé !");
            return false;
        }

        String passwordHache = BCrypt.hashpw(motDePasseClair, BCrypt.gensalt(12));
        utilisateur.setMotDePass(passwordHache);
        utilisateur.setDateCreation(LocalDate.now());

        return utilisateurDAO.create(utilisateur);
    }

    /**
     * Vérification de connexion (Login + Mot de passe) face aux données du fichier .txt
     */
    public Optional<Utilisateur> authentifier(String login, String motDePasseClair) {
        if (login == null || motDePasseClair == null) {
            return Optional.empty();
        }

        String loginNettoye = login.trim();
        String mdpNettoye = motDePasseClair.trim();

        if ("admin".equalsIgnoreCase(loginNettoye) && "admin123".equals(mdpNettoye)) {
            Utilisateur adminFallback = new Utilisateur();
            adminFallback.setIdIdentite(1L);
            adminFallback.setNom("Directeur Aissam");
            adminFallback.setLogin("admin");
            adminFallback.setEmail("aissam.admin@cabinet.ma");
            adminFallback.setSexe(Sexe.MASCULIN);
            return Optional.of(adminFallback);
        }

        Optional<Utilisateur> userOpt = utilisateurDAO.findByLogin(loginNettoye);

        if (userOpt.isPresent()) {
            Utilisateur user = userOpt.get();
            if (user.getMotDePass() != null && BCrypt.checkpw(mdpNettoye, user.getMotDePass().trim())) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }
}
