package com.cabinet;

import com.cabinet.service.AuthentificationService;
import com.cabinet.service.ConsultationService;
import com.cabinet.dao.impl.PatientDAOImpl;
import com.cabinet.dao.impl.RendezVousDAOImpl;
import com.cabinet.dao.impl.ConsultationDAOImpl;
import com.cabinet.dao.interfaces.PatientDAO;
import com.cabinet.dao.interfaces.RendezVousDAO;
import com.cabinet.dao.interfaces.ConsultationDAO;
import com.cabinet.model.Patient;
import com.cabinet.model.RendezVous;
import com.cabinet.model.Consultation;
import com.cabinet.model.Utilisateur;
import com.cabinet.model.enums.Assurance;
import com.cabinet.model.enums.Sexe;
import com.cabinet.model.enums.StatutRendezVous;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        System.out.println("=======================================================================");
        System.out.println("                     LOGICIEL CABINET MEDICAL                          ");
        System.out.println("=======================================================================");

        String repertoireCourant = new java.io.File(".").getAbsolutePath();
        System.out.println("Répertoire de travail : " + repertoireCourant);


        AuthentificationService authService = new AuthentificationService();
        System.out.println("\n[1/4] Tentative de connexion de l'administrateur...");
        Optional<Utilisateur> session = authService.authentifier("admin", "admin123");

        if (session.isPresent()) {
            Utilisateur admin = session.get();
            System.out.println("Succès ! Connecté en tant que : " + admin.getNom());


            System.out.println("\n[2/4] Enregistrement d'un nouveau patient...");
            PatientDAO patientDAO = new PatientDAOImpl();

            Patient nouveauPatient = new Patient();
            nouveauPatient.setNom("Meryem Alami");
            nouveauPatient.setDateDeNaissance(LocalDate.of(1998, 11, 23));
            nouveauPatient.setSexe(Sexe.FEMININ);
            nouveauPatient.setAdresse("Hassan, Rabat");
            nouveauPatient.setTelephone("+212677889900");
            nouveauPatient.setAssurance(Assurance.CNSS);
            nouveauPatient.setCreePar(admin.getLogin());
            nouveauPatient.setDateCreation(LocalDate.now());

            if (patientDAO.save(nouveauPatient)) {
                System.out.println("Patient enregistré avec succès ! ID affecté : " + nouveauPatient.getIdPatient());


                System.out.println("\n[3/4] Planification d'un rendez-vous de contrôle...");
                RendezVousDAO rdvDAO = new RendezVousDAOImpl();

                RendezVous rdv = new RendezVous();
                rdv.setIdPatient(nouveauPatient.getIdPatient());
                rdv.setIdMedecin(admin.getIdIdentite());
                rdv.setDateRendezVous(LocalDate.now().plusDays(1));
                rdv.setHeureRendezVous(LocalTime.of(14, 30));
                rdv.setMotif("Suivi annuel et contrôle tension");
                rdv.setStatut(StatutRendezVous.PLANIFIE);

                if (rdvDAO.save(rdv)) {
                    System.out.println("Rendez-vous planifié avec succès ! ID Rendez-vous : " + rdv.getIdRendezVous());
                    System.out.println("  Statut initial : " + rdv.getStatut());


                    System.out.println("\n[4/4] Prise en charge médicale (Génération de la consultation)...");
                    ConsultationService consultationService = new ConsultationService();

                    String observations = "Patient stable. Légère fatigue signalée.";
                    String diagnostic = "Migraine passagère liée au stress.";
                    String ordonnance = "Paracétamol 1g (3x/jour pendant 3 jours), Magnésium B6 (1x/jour pendant 1 mois)";

                    boolean consultationReussie = consultationService.genererConsultation(
                            rdv.getIdRendezVous(),
                            observations,
                            diagnostic,
                            ordonnance
                    );

                    if (consultationReussie) {
                        System.out.println("Consultation et ordonnance enregistrées avec succès !");


                        Optional<RendezVous> rdvMisAJour = rdvDAO.findById(rdv.getIdRendezVous());
                        rdvMisAJour.ifPresent(value -> System.out.println("Statut mis à jour du Rendez-vous : " + value.getStatut()));


                        ConsultationDAO consDAO = new ConsultationDAOImpl();
                        List<Consultation> consultationsStockees = consDAO.findAll();
                        System.out.println("\n=======================================================================");
                        System.out.println("Nombre total de consultations en base de données : " + consultationsStockees.size());
                        System.out.println("=======================================================================");
                    } else {
                        System.out.println("Échec lors de la création de la consultation.");
                    }
                } else {
                    System.out.println("Échec lors de la sauvegarde du rendez-vous.");
                }
            } else {
                System.out.println("Échec lors de la sauvegarde du patient.");
            }
        } else {
            System.out.println("Échec de l'authentification globale de l'application.");
        }
    }
}
