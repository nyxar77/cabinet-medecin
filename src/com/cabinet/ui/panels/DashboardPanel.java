package com.cabinet.ui.panels;

import com.cabinet.dao.impl.ConsultationDAOImpl;
import com.cabinet.dao.impl.RendezVousDAOImpl;
import com.cabinet.dao.interfaces.ConsultationDAO;
import com.cabinet.dao.interfaces.RendezVousDAO;
import com.cabinet.model.Consultation;
import com.cabinet.model.Patient;
import com.cabinet.model.RendezVous;
import com.cabinet.model.enums.StatutRendezVous;
import com.cabinet.service.PatientService;
import com.cabinet.ui.components.StatCard;
import com.cabinet.ui.components.StyledTable;
import com.cabinet.ui.utils.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class DashboardPanel extends JPanel {
    private final PatientService patientService = new PatientService();
    private final RendezVousDAO rendezVousDAO = new RendezVousDAOImpl();
    private final ConsultationDAO consultationDAO = new ConsultationDAOImpl();
    private List<Patient> patients;
    private List<RendezVous> rendezVous;
    private List<Consultation> consultations;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(28, 32, 28, 32));
        loadData();
        buildUI();
    }

    private void loadData() {
        patients = patientService.récupérerTousLesPatients();
        rendezVous = rendezVousDAO.findAll();
        consultations = consultationDAO.findAll();
    }

    private void buildUI() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 24, 0));

        JLabel title = new JLabel("Tableau de bord");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel date = new JLabel(java.time.LocalDate.now().toString());
        date.setFont(UITheme.FONT_BODY);
        date.setForeground(UITheme.TEXT_MUTED);

        header.add(title, BorderLayout.WEST);
        header.add(date, BorderLayout.EAST);


        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        statsPanel.setOpaque(false);
        LocalDate today = LocalDate.now();
        long rdvToday = rendezVous.stream().filter(r -> today.equals(r.getDateRendezVous())).count();
        long consultationsThisMonth = consultations.stream()
            .filter(c -> c.getDateConsultation() != null
                && c.getDateConsultation().getMonth() == today.getMonth()
                && c.getDateConsultation().getYear() == today.getYear())
            .count();
        long pending = rendezVous.stream().filter(r -> r.getStatut() == StatutRendezVous.PLANIFIE).count();
        statsPanel.add(new StatCard("P", "Patients", String.valueOf(patients.size()), UITheme.PRIMARY));
        statsPanel.add(new StatCard("R", "Rendez-vous aujourd'hui", String.valueOf(rdvToday), UITheme.SUCCESS));
        statsPanel.add(new StatCard("C", "Consultations ce mois", String.valueOf(consultationsThisMonth), UITheme.INFO));
        statsPanel.add(new StatCard("E", "En attente", String.valueOf(pending), UITheme.WARNING));


        JPanel recentSection = new JPanel(new GridLayout(1, 2, 20, 0));
        recentSection.setOpaque(false);
        recentSection.setBorder(new EmptyBorder(24, 0, 0, 0));

        recentSection.add(buildRecentAppointments());
        recentSection.add(buildRecentPatients());

        JPanel content = new JPanel(new BorderLayout(0, 0));
        content.setOpaque(false);
        content.add(statsPanel, BorderLayout.NORTH);
        content.add(recentSection, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildRecentAppointments() {
        JPanel panel = buildSectionPanel("Prochains rendez-vous");

        StyledTable table = new StyledTable(new String[]{"Patient", "Heure", "Motif", "Statut"});
        rendezVous.stream()
            .filter(r -> r.getDateRendezVous() == null || !r.getDateRendezVous().isBefore(LocalDate.now()))
            .limit(5)
            .forEach(r -> table.addRow(
                patientName(r.getIdPatient()),
                r.getHeureRendezVous() != null ? r.getHeureRendezVous().toString() : "",
                r.getMotif() != null ? r.getMotif() : "",
                badge(r.getStatut() != null ? r.getStatut().name() : "", UITheme.WARNING)
            ));

        panel.add(table.inScrollPane(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRecentPatients() {
        JPanel panel = buildSectionPanel("Derniers patients enregistrés");

        StyledTable table = new StyledTable(new String[]{"Nom", "Date naissance", "Assurance", "Téléphone"});
        patients.stream()
            .skip(Math.max(0, patients.size() - 5))
            .forEach(p -> table.addRow(
                p.getNom() != null ? p.getNom() : "",
                p.getDateDeNaissance() != null ? p.getDateDeNaissance().toString() : "",
                p.getAssurance() != null ? p.getAssurance().name() : "",
                p.getTelephone() != null ? p.getTelephone() : ""
            ));

        panel.add(table.inScrollPane(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSectionPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            new EmptyBorder(18, 18, 18, 18)
        ));

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        lbl.setBorder(new EmptyBorder(0, 0, 8, 0));
        panel.add(lbl, BorderLayout.NORTH);
        return panel;
    }

    private String badge(String text, Color color) {
        return text;
    }

    private String patientName(Long idPatient) {
        return patientService.trouverPatientParId(idPatient)
            .map(Patient::getNom)
            .orElse("Patient #" + idPatient);
    }
}
